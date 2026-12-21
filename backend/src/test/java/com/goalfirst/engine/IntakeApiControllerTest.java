package com.goalfirst.engine;

import com.goalfirst.engine.common.exception.ConflictException;
import com.goalfirst.engine.common.exception.GlobalExceptionHandler;
import com.goalfirst.engine.common.exception.ResourceNotFoundException;
import com.goalfirst.engine.affordability.model.AffordabilityResult;
import com.goalfirst.engine.affordability.model.AffordabilityStatus;
import com.goalfirst.engine.affordability.model.FeasibilityAlternative;
import com.goalfirst.engine.affordability.model.FeasibilityReason;
import com.goalfirst.engine.affordability.model.FeasibilityStatus;
import com.goalfirst.engine.affordability.model.GoalFeasibilityResult;
import com.goalfirst.engine.calculation.model.CalculationResult;
import com.goalfirst.engine.funding.dto.GoalFundingResponse;
import com.goalfirst.engine.goal.controller.GoalController;
import com.goalfirst.engine.goal.dto.GoalAnalysisRequest;
import com.goalfirst.engine.goal.dto.GoalResponse;
import com.goalfirst.engine.goal.dto.UpdateGoalRequest;
import com.goalfirst.engine.goal.enums.GoalPriority;
import com.goalfirst.engine.goal.enums.GoalType;
import com.goalfirst.engine.goal.service.GoalService;
import com.goalfirst.engine.profile.controller.ProfileController;
import com.goalfirst.engine.profile.dto.FinancialProfileResponse;
import com.goalfirst.engine.profile.enums.IncomeStability;
import com.goalfirst.engine.profile.enums.RiskPreference;
import com.goalfirst.engine.profile.service.FinancialProfileService;
import com.goalfirst.engine.planning.model.GoalPlanningResponse;
import com.goalfirst.engine.planning.service.GoalPlanningOrchestrator;
import com.goalfirst.engine.user.controller.UserController;
import com.goalfirst.engine.user.dto.UserResponse;
import com.goalfirst.engine.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.StaticApplicationContext;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.validation.beanvalidation.SpringConstraintValidatorFactory;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.Instant;
import java.util.UUID;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class IntakeApiControllerTest {

    private static final Clock API_CLOCK = Clock.system(ZoneId.of("Asia/Kolkata"));

    private final UserService userService = mock(UserService.class);
    private final FinancialProfileService financialProfileService = mock(FinancialProfileService.class);
    private final GoalService goalService = mock(GoalService.class);
    private final GoalPlanningOrchestrator planningOrchestrator = mock(GoalPlanningOrchestrator.class);
    private MockMvc mockMvc;
    private StaticApplicationContext validatorContext;
    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {
        validatorContext = new StaticApplicationContext();
        validatorContext.getBeanFactory().registerSingleton("clock", API_CLOCK);
        validator = new LocalValidatorFactoryBean();
        validator.setConstraintValidatorFactory(new SpringConstraintValidatorFactory(
                validatorContext.getAutowireCapableBeanFactory()));
        validator.afterPropertiesSet();
        mockMvc = standaloneSetup(
                new UserController(userService),
                new ProfileController(financialProfileService),
                new GoalController(goalService, planningOrchestrator))
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @AfterEach
    void tearDown() {
        validator.close();
        validatorContext.close();
    }

    @Test
    void createsUserAndReturnsGeneratedId() throws Exception {
        UUID userId = UUID.randomUUID();
        when(userService.createUser(any())).thenReturn(
                new UserResponse(userId, "Aarav", "aarav@example.test", 23, Instant.now()));

        mockMvc.perform(post("/api/v1/users")
                        .contentType("application/json")
                        .content("""
                                {"name":"Aarav","email":"aarav@example.test","age":23}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.age").value(23));

        verify(userService).createUser(any());
    }

    @Test
    void rejectsBlankNameInvalidAgeAndInvalidEmail() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .contentType("application/json")
                        .content("""
                                {"name":" ","email":"valid@example.test","age":23}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("name"));

        mockMvc.perform(post("/api/v1/users")
                        .contentType("application/json")
                        .content("""
                                {"name":"Aarav","email":"valid@example.test","age":12}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("age"));

        mockMvc.perform(post("/api/v1/users")
                        .contentType("application/json")
                        .content("""
                                {"name":"Aarav","email":"not-an-email","age":23}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void duplicateEmailReturnsConflict() throws Exception {
        when(userService.createUser(any())).thenThrow(new ConflictException("A user with this email already exists"));

        mockMvc.perform(post("/api/v1/users")
                        .contentType("application/json")
                        .content("""
                                {"name":"Aarav","email":"aarav@example.test","age":23}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("CONFLICT"));
    }

    @Test
    void acceptsValidProfileAndRejectsNegativeFinancialValues() throws Exception {
        UUID userId = UUID.randomUUID();
        when(financialProfileService.upsertProfile(eq(userId), any())).thenReturn(
                new FinancialProfileResponse(
                        userId,
                        new BigDecimal("35000"),
                        IncomeStability.UNKNOWN,
                        null,
                        null,
                        null,
                        null,
                        null,
                        RiskPreference.NOT_PROVIDED));

        mockMvc.perform(put("/api/v1/users/{userId}/financial-profile", userId)
                        .contentType("application/json")
                        .content("""
                                {"monthlyNetIncome":35000,"incomeStability":"UNKNOWN",
                                 "riskPreference":"NOT_PROVIDED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.essentialExpenses").doesNotExist())
                .andExpect(jsonPath("$.emergencyFundAmount").doesNotExist());

        mockMvc.perform(put("/api/v1/users/{userId}/financial-profile", userId)
                        .contentType("application/json")
                        .content("""
                                {"monthlyNetIncome":35000,"incomeStability":"UNKNOWN",
                                 "essentialExpenses":-1,"riskPreference":"NOT_PROVIDED"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("essentialExpenses"));

        mockMvc.perform(put("/api/v1/users/{userId}/financial-profile", userId)
                        .contentType("application/json")
                        .content("""
                                {"monthlyNetIncome":35000.123,"incomeStability":"UNKNOWN",
                                 "riskPreference":"NOT_PROVIDED"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("monthlyNetIncome"));
    }

    @Test
    void retrievesFinancialProfile() throws Exception {
        UUID userId = UUID.randomUUID();
        when(financialProfileService.getFinancialProfile(userId)).thenReturn(
                new FinancialProfileResponse(
                        userId,
                        new BigDecimal("35000"),
                        IncomeStability.UNKNOWN,
                        null,
                        null,
                        null,
                        null,
                        null,
                        RiskPreference.NOT_PROVIDED));

        mockMvc.perform(get("/api/v1/users/{userId}/financial-profile", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.monthlyNetIncome").value(35000))
                .andExpect(jsonPath("$.essentialExpenses").doesNotExist())
                .andExpect(jsonPath("$.emergencyFundAmount").doesNotExist());
    }

    @Test
    void missingProfileUserReturnsNotFound() throws Exception {
        UUID userId = UUID.randomUUID();
        when(financialProfileService.upsertProfile(eq(userId), any()))
                .thenThrow(new ResourceNotFoundException("User not found"));

        mockMvc.perform(put("/api/v1/users/{userId}/financial-profile", userId)
                        .contentType("application/json")
                        .content("""
                                {"monthlyNetIncome":35000,"incomeStability":"UNKNOWN",
                                 "riskPreference":"NOT_PROVIDED"}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("NOT_FOUND"));
    }

    @Test
    void createsGoalAndRejectsInvalidGoalOrFundingInputs() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID goalId = UUID.randomUUID();
        when(goalService.createGoal(eq(userId), any())).thenReturn(sampleGoal(goalId, userId));

        mockMvc.perform(post("/api/v1/users/{userId}/goals", userId)
                        .contentType("application/json")
                        .content(validGoalRequest()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.goalId").value(goalId.toString()))
                .andExpect(jsonPath("$.goalFunding.existingSavings").value(40000))
                .andExpect(jsonPath("$.financialProfile.monthlyNetIncome").value(35000));

        mockMvc.perform(post("/api/v1/users/{userId}/goals", userId)
                        .contentType("application/json")
                        .content(validGoalRequest().replace("\"currentCost\":120000", "\"currentCost\":-1")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/users/{userId}/goals", userId)
                        .contentType("application/json")
                        .content(validGoalRequest().replace("\"existingSavings\":40000", "\"existingSavings\":-1")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/users/{userId}/goals", userId)
                        .contentType("application/json")
                        .content(validGoalRequest().replace(
                                "\"plannedMonthlyContribution\":3000",
                                "\"plannedMonthlyContribution\":-1")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsGoalDeadlinesOutsideMvpHorizonAndMissingFlexibility() throws Exception {
        UUID userId = UUID.randomUUID();
        String base = validGoalRequest();

        mockMvc.perform(post("/api/v1/users/{userId}/goals", userId)
                        .contentType("application/json")
                        .content(validGoalRequest(LocalDate.now(API_CLOCK).plusMonths(5))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("deadlineDate"));

        mockMvc.perform(post("/api/v1/users/{userId}/goals", userId)
                        .contentType("application/json")
                        .content(validGoalRequest(LocalDate.now(API_CLOCK).plusMonths(37))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("deadlineDate"));

        mockMvc.perform(post("/api/v1/users/{userId}/goals", userId)
                        .contentType("application/json")
                        .content(base.replace("\"deadlineFlexible\":false,", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("deadlineFlexible"));

        when(goalService.createGoal(eq(userId), any())).thenReturn(sampleGoal(UUID.randomUUID(), userId));
        mockMvc.perform(post("/api/v1/users/{userId}/goals", userId)
                        .contentType("application/json")
                        .content(validGoalRequest(LocalDate.now(API_CLOCK).plusMonths(6))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/users/{userId}/goals", userId)
                        .contentType("application/json")
                        .content(validGoalRequest(LocalDate.now(API_CLOCK).plusMonths(36))))
                .andExpect(status().isCreated());
    }

    @Test
    void rejectsMissingDeadlineAndInvalidEnums() throws Exception {
        UUID userId = UUID.randomUUID();
        String request = validGoalRequest();

        mockMvc.perform(post("/api/v1/users/{userId}/goals", userId)
                        .contentType("application/json")
                        .content(request.replaceFirst("\"deadlineDate\":\"[^\"]+\",", "")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/users/{userId}/goals", userId)
                        .contentType("application/json")
                        .content(request.replace("\"goalType\":\"VEHICLE\"", "\"goalType\":\"INVALID\"")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"));
    }

    @Test
    void unknownGoalUserAndGoalReturnNotFound() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID goalId = UUID.randomUUID();
        when(goalService.createGoal(eq(userId), any()))
                .thenThrow(new ResourceNotFoundException("User not found"));
        when(goalService.getGoal(goalId)).thenThrow(new ResourceNotFoundException("Goal not found"));

        mockMvc.perform(post("/api/v1/users/{userId}/goals", userId)
                        .contentType("application/json")
                        .content(validGoalRequest()))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/goals/{goalId}", goalId))
                .andExpect(status().isNotFound());
    }

    @Test
    void retrievesCompleteGoalAndOptionalProfileData() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID goalId = UUID.randomUUID();
        when(goalService.getGoal(goalId)).thenReturn(sampleGoal(goalId, userId));

        mockMvc.perform(get("/api/v1/goals/{goalId}", goalId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.deadlineFlexible").value(false))
                .andExpect(jsonPath("$.goalFunding.plannedMonthlyContribution").value(3000))
                .andExpect(jsonPath("$.financialProfile.incomeStability").value("UNKNOWN"))
                .andExpect(jsonPath("$.financialProfile.essentialExpenses").doesNotExist());
    }

    @Test
    void analyzesGoalAndValidatesExplicitAssumptions() throws Exception {
        UUID goalId = UUID.randomUUID();
        when(planningOrchestrator.analyze(eq(goalId), any())).thenReturn(completePlanningResponse(goalId));

        mockMvc.perform(post("/api/v1/goals/{goalId}/analysis", goalId)
                        .contentType("application/json")
                        .content("""
                                {"annualInflation":0.05,"annualReturn":0.03}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.goalId").value(goalId.toString()))
                .andExpect(jsonPath("$.calculation.futureGoalCost").value(132300.00))
                .andExpect(jsonPath("$.calculation.futureValueExistingSavings").value(42436.00))
                .andExpect(jsonPath("$.calculation.futureValueMonthlyContributions").value(74079.49))
                .andExpect(jsonPath("$.calculation.projectedTotalFunds").value(116515.49))
                .andExpect(jsonPath("$.calculation.fundingShortfall").value(15784.51))
                .andExpect(jsonPath("$.calculation.requiredMonthlyContribution").value(3639.23))
                .andExpect(jsonPath("$.calculation.currentGoalCost").value(120000.00))
                .andExpect(jsonPath("$.calculation.annualInflation").value(0.05))
                .andExpect(jsonPath("$.calculation.annualReturn").value(0.03))
                .andExpect(jsonPath("$.calculation.monthsToGoal").value(24))
                .andExpect(jsonPath("$.calculation.existingSavings").value(40000.00))
                .andExpect(jsonPath("$.calculation.plannedMonthlyContribution").value(3000.00))
                .andExpect(jsonPath("$.affordability.monthlySurplus").value(12000.00))
                .andExpect(jsonPath("$.affordability.affordableContributionCap").value(9000.00))
                .andExpect(jsonPath("$.affordability.status").value("CALCULATED"))
                .andExpect(jsonPath("$.feasibility.status").value("ACHIEVABLE_WITH_ADJUSTMENT"))
                .andExpect(jsonPath("$.feasibility.requiredMonthlyContribution").value(3639.23))
                .andExpect(jsonPath("$.feasibility.plannedMonthlyContribution").value(3000.00))
                .andExpect(jsonPath("$.feasibility.affordableContributionCap").value(9000.00))
                .andExpect(jsonPath("$.feasibility.adjustedMonthlyContribution").value(3639.23))
                .andExpect(jsonPath("$.feasibility.alternatives[0]").value("INCREASE_CONTRIBUTION"));
        verify(planningOrchestrator).analyze(eq(goalId), any(GoalAnalysisRequest.class));

        mockMvc.perform(post("/api/v1/goals/{goalId}/analysis", goalId)
                        .contentType("application/json")
                        .content("""
                                {"annualInflation":-1,"annualReturn":0.03}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("annualInflation"));

        mockMvc.perform(post("/api/v1/goals/{goalId}/analysis", goalId)
                        .contentType("application/json")
                        .content("""
                                {"annualInflation":0.05,"annualReturn":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("annualReturn"));

        mockMvc.perform(post("/api/v1/goals/{goalId}/analysis", goalId)
                        .contentType("application/json")
                        .content("""
                                {"annualReturn":0.03}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("annualInflation"));

        mockMvc.perform(post("/api/v1/goals/{goalId}/analysis", goalId)
                        .contentType("application/json")
                        .content("""
                                {"annualInflation":0.05}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("annualReturn"));

        mockMvc.perform(post("/api/v1/goals/{goalId}/analysis", "not-a-uuid")
                        .contentType("application/json")
                        .content("""
                                {"annualInflation":0.05,"annualReturn":0.03}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("INVALID_REQUEST"));

        when(planningOrchestrator.analyze(eq(goalId), any()))
                .thenThrow(new ResourceNotFoundException("Goal not found"));
        mockMvc.perform(post("/api/v1/goals/{goalId}/analysis", goalId)
                        .contentType("application/json")
                        .content("""
                                {"annualInflation":0.05,"annualReturn":0.03}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.errorCode").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Goal not found"))
                .andExpect(jsonPath("$.fieldErrors").isEmpty());
    }

    @Test
    void planningResponsePreservesCalculationWhenAffordabilityDataIsMissing() throws Exception {
        UUID goalId = UUID.randomUUID();
        CalculationResult calculation = aaravCalculation();
        GoalPlanningResponse response = new GoalPlanningResponse(
                goalId,
                calculation,
                new AffordabilityResult(
                        null,
                        null,
                        AffordabilityStatus.INSUFFICIENT_DATA,
                        List.of("essentialExpenses", "emiTotal", "otherCommitments", "cashBuffer")),
                new GoalFeasibilityResult(
                        FeasibilityStatus.INSUFFICIENT_DATA,
                        new BigDecimal("3639.23"),
                        new BigDecimal("3000.00"),
                        null,
                        null,
                        List.of(FeasibilityAlternative.REQUEST_MISSING_DATA),
                        List.of(FeasibilityReason.AFFORDABILITY_DATA_IS_INCOMPLETE)));
        when(planningOrchestrator.analyze(eq(goalId), any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/goals/{goalId}/analysis", goalId)
                        .contentType("application/json")
                        .content("""
                                {"annualInflation":0.05,"annualReturn":0.03}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.calculation.futureGoalCost").value(132300.00))
                .andExpect(jsonPath("$.affordability.monthlySurplus").hasJsonPath())
                .andExpect(jsonPath("$.affordability.monthlySurplus").value(nullValue()))
                .andExpect(jsonPath("$.affordability.affordableContributionCap").hasJsonPath())
                .andExpect(jsonPath("$.affordability.affordableContributionCap").value(nullValue()))
                .andExpect(jsonPath("$.affordability.status").value("INSUFFICIENT_DATA"))
                .andExpect(jsonPath("$.affordability.missingFields[0]").value("essentialExpenses"))
                .andExpect(jsonPath("$.feasibility.status").value("INSUFFICIENT_DATA"))
                .andExpect(jsonPath("$.feasibility.alternatives[0]").value("REQUEST_MISSING_DATA"));
    }

    private GoalPlanningResponse completePlanningResponse(UUID goalId) {
        return new GoalPlanningResponse(
                goalId,
                aaravCalculation(),
                new AffordabilityResult(
                        new BigDecimal("12000.00"),
                        new BigDecimal("9000.00"),
                        AffordabilityStatus.CALCULATED,
                        List.of()),
                new GoalFeasibilityResult(
                        FeasibilityStatus.ACHIEVABLE_WITH_ADJUSTMENT,
                        new BigDecimal("3639.23"),
                        new BigDecimal("3000.00"),
                        new BigDecimal("9000.00"),
                        new BigDecimal("3639.23"),
                        List.of(FeasibilityAlternative.INCREASE_CONTRIBUTION),
                        List.of(FeasibilityReason.PLANNED_CONTRIBUTION_BELOW_REQUIRED_AMOUNT)));
    }

    private CalculationResult aaravCalculation() {
        return new CalculationResult(
                new BigDecimal("132300.00"),
                new BigDecimal("42436.00"),
                new BigDecimal("74079.49"),
                new BigDecimal("116515.49"),
                new BigDecimal("15784.51"),
                new BigDecimal("3639.23"),
                new BigDecimal("120000.00"),
                new BigDecimal("0.05"),
                new BigDecimal("0.03"),
                24,
                new BigDecimal("40000.00"),
                new BigDecimal("3000.00"));
    }

    @Test
    void deletesGoalWithNoContentAndMapsUnknownGoalToNotFound() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID goalId = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/users/{userId}/goals/{goalId}", userId, goalId))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        verify(goalService).deleteGoal(userId, goalId);

        doThrow(new ResourceNotFoundException("Goal not found"))
                .when(goalService).deleteGoal(eq(userId), eq(goalId));
        mockMvc.perform(delete("/api/v1/users/{userId}/goals/{goalId}", userId, goalId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("NOT_FOUND"));

        UUID unknownUserId = UUID.randomUUID();
        doThrow(new ResourceNotFoundException("User not found"))
                .when(goalService).deleteGoal(eq(unknownUserId), eq(goalId));
        mockMvc.perform(delete("/api/v1/users/{userId}/goals/{goalId}", unknownUserId, goalId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    void retrievesAllGoalsForAUser() throws Exception {
        UUID userId = UUID.randomUUID();
        when(goalService.getAllGoalsByUserId(userId)).thenReturn(List.of(
                new com.goalfirst.engine.goal.dto.GoalListItemResponse(
                        UUID.randomUUID(),
                        "Bike",
                        GoalType.VEHICLE,
                        new BigDecimal("120000"),
                        LocalDate.now(API_CLOCK).plusMonths(24),
                        false,
                        GoalPriority.HIGH,
                        new GoalFundingResponse(new BigDecimal("40000"), new BigDecimal("3000")))));

        mockMvc.perform(get("/api/v1/users/{userId}/goals", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Bike"))
                .andExpect(jsonPath("$[0].financialProfile").doesNotExist())
                .andExpect(jsonPath("$[0].goalFunding.existingSavings").value(40000));
    }

    @Test
    void updatesGoalAndRejectsInvalidUpdateFields() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID goalId = UUID.randomUUID();
        when(goalService.updateGoal(eq(userId), eq(goalId), any()))
                .thenReturn(sampleGoal(goalId, userId));

        mockMvc.perform(put("/api/v1/users/{userId}/goals/{goalId}", userId, goalId)
                        .contentType("application/json")
                        .content(validGoalRequest()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.goalId").value(goalId.toString()));

        mockMvc.perform(put("/api/v1/users/{userId}/goals/{goalId}", userId, goalId)
                        .contentType("application/json")
                        .content(validGoalRequest().replace("\"currentCost\":120000", "\"currentCost\":-1")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/v1/users/{userId}/goals/{goalId}", userId, goalId)
                        .contentType("application/json")
                        .content(validGoalRequest().replace("\"existingSavings\":40000", "\"existingSavings\":-1")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/v1/users/{userId}/goals/{goalId}", userId, goalId)
                        .contentType("application/json")
                        .content(validGoalRequest().replace(
                                "\"plannedMonthlyContribution\":3000",
                                "\"plannedMonthlyContribution\":-1")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/v1/users/{userId}/goals/{goalId}", userId, goalId)
                        .contentType("application/json")
                        .content(validGoalRequest(LocalDate.now(API_CLOCK).plusMonths(5))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/v1/users/{userId}/goals/{goalId}", userId, goalId)
                        .contentType("application/json")
                        .content(validGoalRequest(LocalDate.now(API_CLOCK).plusMonths(37))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/api/v1/users/{userId}/goals/{goalId}", userId, goalId)
                        .contentType("application/json")
                        .content(validGoalRequest().replaceFirst("\"deadlineDate\":\"[^\"]+\",", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("deadlineDate"));
    }

    private GoalResponse sampleGoal(UUID goalId, UUID userId) {
        return new GoalResponse(
                goalId,
                userId,
                "Bike",
                GoalType.VEHICLE,
                new BigDecimal("120000"),
                LocalDate.of(2030, 1, 1),
                false,
                GoalPriority.HIGH,
                new GoalFundingResponse(new BigDecimal("40000"), new BigDecimal("3000")),
                new FinancialProfileResponse(
                        userId,
                        new BigDecimal("35000"),
                        IncomeStability.UNKNOWN,
                        null,
                        null,
                        null,
                        null,
                        null,
                        RiskPreference.NOT_PROVIDED));
    }

    private String validGoalRequest() {
        return validGoalRequest(LocalDate.now(API_CLOCK).plusMonths(24));
    }

    private String validGoalRequest(LocalDate deadline) {
        return """
                {"title":"Bike","goalType":"VEHICLE","currentCost":120000,
                 "deadlineDate":"%s","deadlineFlexible":false,"priority":"HIGH",
                 "goalFunding":{"existingSavings":40000,"plannedMonthlyContribution":3000}}
                """.formatted(deadline);
    }
}
