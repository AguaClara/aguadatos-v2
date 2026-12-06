package com.example.aguadatos_v2

import android.os.Build
import android.os.Bundle
import android.util.Log
import android.util.Log.i
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.composable
import com.example.aguadatos_v2.data.CoagulantRecord
import com.example.aguadatos_v2.ui.screens.WelcomePage
import com.example.aguadatos_v2.ui.screens.Chlorine
import com.example.aguadatos_v2.ui.screens.ClarifiedSubmission
import com.example.aguadatos_v2.ui.screens.ClarifiedWater
import com.example.aguadatos_v2.ui.screens.Coagulant
import com.example.aguadatos_v2.ui.screens.CoagulantSubmission
import com.example.aguadatos_v2.ui.screens.CoagulantConfirmScreen
import com.example.aguadatos_v2.ui.screens.Color
import com.example.aguadatos_v2.ui.screens.ConfirmPlant
import com.example.aguadatos_v2.ui.screens.ConfirmScreen
import com.example.aguadatos_v2.ui.screens.CreateParameter
import com.example.aguadatos_v2.ui.screens.DataSubmission
import com.example.aguadatos_v2.ui.screens.EditCoagulant
import com.example.aguadatos_v2.ui.screens.FilteredSubmission
import com.example.aguadatos_v2.ui.screens.FilteredWater
import com.example.aguadatos_v2.ui.screens.FlowSubmission
import com.example.aguadatos_v2.ui.screens.Graph
import com.example.aguadatos_v2.ui.screens.HomeScreen
import com.example.aguadatos_v2.ui.screens.LoginPage
import com.example.aguadatos_v2.ui.screens.PlantConfiguration
import com.example.aguadatos_v2.ui.screens.PlantConfigurationConfirm
import com.example.aguadatos_v2.ui.screens.PlantConfigurationOther
import com.example.aguadatos_v2.ui.screens.PlantFlow
import com.example.aguadatos_v2.ui.screens.RawWater
import com.example.aguadatos_v2.ui.screens.RawWaterSubmission
import com.example.aguadatos_v2.ui.screens.Records
import com.example.aguadatos_v2.ui.screens.SignUp
import com.example.aguadatos_v2.ui.screens.SubmittedConfirmScreen
import com.example.aguadatos_v2.ui.screens.TankVolumes
import com.example.aguadatos_v2.ui.screens.VerificationCode
import com.example.aguadatos_v2.ui.screens.WelcomePage
import com.example.aguadatos_v2.ui.viewmodel.RecordViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.aguadatos_v2.ui.screens.ClarifiedSubmission
import com.example.aguadatos_v2.ui.screens.DataSubmission
import com.example.aguadatos_v2.ui.screens.FilteredSubmission
import com.example.aguadatos_v2.ui.screens.FlowSubmission
import com.example.aguadatos_v2.ui.screens.Graph

import com.example.aguadatos_v2.ui.screens.RawWaterSubmission
import com.example.aguadatos_v2.ui.viewmodels.AuthViewModel
import com.example.aguadatos_v2.ui.viewmodels.DataViewModel
import com.example.aguadatos_v2.ui.viewmodel.RecordViewModel
import com.example.aguadatos_v2.ui.viewmodels.UserSession
import java.time.LocalTime
import java.time.format.DateTimeFormatter

//main activity handles navigation
class MainActivity : ComponentActivity() {
  private val amplifyService: AmplifyService = AguaDatosAmplify

  /**
   * NavController helper functions for processing submissions.
   */
  inline fun <reified T> NavBackStackEntry.getSubmission(key: String): T? {
    return this.savedStateHandle.get<T>(key)
  }

  fun NavController.stashSubmission(key: String, submission: DataSubmission) {
    this.currentBackStackEntry?.savedStateHandle?.set(key, submission)
  }

  fun NavBackStackEntry.resolveSubmission(key: String): DataSubmission? {
    return when (key) {
      "filteredSubmission" -> this.getSubmission<FilteredSubmission>(key)
      "rawWaterSubmission"   -> this.getSubmission<RawWaterSubmission>(key)
      "clarifiedWaterSubmission" -> this.getSubmission<ClarifiedSubmission>(key)
      // "turbiditySubmission" -> this.getSubmission<TurbiditySubmission>(key)
      else -> null
    }
  }
  @RequiresApi(Build.VERSION_CODES.O)
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    amplifyService.configureAmplify(this)

    enableEdgeToEdge()
    setContent {
      //uses navController and navHost to handle all navigation routes
      val navController = rememberNavController()
      val authViewModel: AuthViewModel = viewModel()
      val dataViewModel: DataViewModel = viewModel()
      val recordViewModel: RecordViewModel = viewModel()
      amplifyService.configureAmplify(this);

      Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        NavHost(
          navController = navController,
          startDestination = "welcome",
          modifier = Modifier.padding(innerPadding)
        ) {

          // welcome page route
          composable("welcome") {
            WelcomePage(
              onCreateAccountClick = { navController.navigate("signup") },
              onLoginClick = { navController.navigate("login") }
            )
          }

          //signup route
          composable("signup"){
            SignUp (
              authViewModel = authViewModel,
              onSignUp = { navController.navigate("verification_code") },
              onLogInClick = { navController.navigate("login") }
            )
          }

          //verification code route
          composable("verification_code") {
            VerificationCode(
              authViewModel = authViewModel,
              onSubmitClick = { navController.navigate("home") }
            )
          }

          //confirm plant route
          composable("confirm_plant") {
            ConfirmPlant()
          }

          //login route
          composable("login") {
            LoginPage(
              authViewModel = authViewModel,
              onLoginClick = {
                // do some verification for login info
                // TODO: replace these with actual vals from API call

                val sessionID : Long = -1L // placeholder value
                val plantID : Long = -1L // placeholder value

                // writes the user and plant ID to a local user session object for later user
                UserSession.setSessionInfo(sessionID, plantID);
                navController.navigate("home") },
              onSignupClick = { navController.navigate(route = "signup") }
            )
          }

          //home route
          composable("home") {
            HomeScreen(
              onPlantFlow = { navController.navigate("plant_flow") },
              onRawWaterTurbidity = { navController.navigate("raw_water") },
              onCoagulantDosage = { navController.navigate("coagulant") },
              onFilteredWaterTurbidity = { navController.navigate("filtered_water") },
              onClarifiedWaterTurbidity = { navController.navigate("clarified_water") },
              onChlorineDosage = { navController.navigate("chlorine") },
              onColor = { navController.navigate("color") },
              onTankVolumes = { navController.navigate("tank_volumes") },
              onHomeClick = {},
              onRecordsClick = {navController.navigate("records")},
              onGraphsClick = {navController.navigate("graphs")},
              onProfileClick = { navController.navigate("plant_configuration") }
            )
          }

          //records route
          composable("records") {
            Records(
              recordViewModel = recordViewModel,
              onHomeClick = { navController.navigate("home") },
              onBackClick = { navController.popBackStack() },
              onRecordsClick = { navController.navigate("records") },
              onGraphsClick = { navController.navigate("graphs") },
              onProfileClick = { navController.navigate("plant_configuration") },
              onEditCoagulantClick = { id ->
                navController.navigate("edit_coagulant/$id")
              }
            )
          }

          // edit coagulant route
          composable("edit_coagulant/{recordId}") { backStackEntry ->
            val recordId = backStackEntry.arguments
              ?.getString("recordId")
              ?.toIntOrNull()

            val record = recordViewModel.coagulantRecords
              .collectAsState()
              .value
              .find { it.id == recordId }

            if (record != null) {
              EditCoagulant(
                record = record,
                onBackClick = {
                  navController.popBackStack()
                },
                onSaveClick = { updatedRecord ->
                  recordViewModel.updateCoagulant(updatedRecord)
                  navController.popBackStack()
                }
              )
            }
          }

          //graphs route
          composable(route = "graphs"){
            val viewModel: RecordViewModel = viewModel()
            val graphData by viewModel.graphData.collectAsState()
            Graph(
              graphData = graphData,
              onBackClick = {navController.popBackStack()},
              onHomeClick = {navController.navigate("home")},
              onRecordsClick = {navController.navigate("records")},
              onProfileClick = {navController.navigate("plant_configuration")}
            )
          }

          //chlorine route
          composable("chlorine") {
            Chlorine(
              onBackClick = { navController.popBackStack() },
              onSubmitClick = { submission ->
                recordViewModel.saveChlorine(
                  sliderPos = submission.sliderPos,
                  newSliderPos = submission.newSliderPos,
                  waterInflow = submission.waterInflow,
                  startVolume = submission.startVolume,
                  endVolume = submission.endVolume,
                  timeElapsed = submission.timeElapsed,
                  sliderPosOverDose = submission.sliderPosOverDose,
                  chemFlowRate = submission.chemFlowRate
                )
                navController.popBackStack()
              },
              onHomeClick = { navController.navigate("home") },
              onRecordsClick = { navController.navigate("records") },
              onGraphsClick = { navController.navigate("graphs")},
              onProfileClick = { navController.navigate("plant_configuration") },
              dataViewModel = dataViewModel
            )
          }

          //clarified water route
          composable("clarified_water"){
            ClarifiedWater(
              onBackClick = {navController.popBackStack()},
              onSubmitClick = { submission ->
                navController.stashSubmission("filteredSubmission", submission)
                navController.navigate("confirmation/filteredSubmission")
              },
              onHomeClick = {navController.navigate("home")},
              onRecordsClick = {navController.navigate("records")},
              onGraphsClick = { navController.navigate("graphs")},
              onProfileClick = { navController.navigate("plant_configuration") },
              dataViewModel = dataViewModel
            )
          }

          //color route
          composable("color") {
            Color(
                dataViewModel = dataViewModel,
                onBackClick = { navController.popBackStack() },
                onSubmitClick = { value ->
                    recordViewModel.saveColor(value)
                    navController.popBackStack()
                },
                onHomeClick = { navController.navigate("home") },
                { navController.navigate("records") },
                onGraphsClick = { navController.navigate("graphs") },
                onProfileClick = { navController.navigate("plant_configuration") }
            )
          }

          //tank volumes route
          composable("tank_volumes") {
            TankVolumes(
                onBackClick = { navController.popBackStack() },
                onSubmitClick = { coagulantTank1, coagulantTank2, chlorineTank1, chlorineTank2 ->
                  recordViewModel.saveTankVolumes(
                    coagulantTank1,
                    coagulantTank2,
                    chlorineTank1,
                    chlorineTank2
                  )
                  navController.popBackStack()
                },
                onHomeClick = { navController.navigate("home") },
                onRecordsClick = { navController.navigate("records") },
                onGraphsClick = { navController.navigate("graphs") },
                onProfileClick = { navController.navigate("plant_configuration") },
                dataViewModel = dataViewModel
            )
          }

          //filtered water route
          composable("filtered_water"){
            FilteredWater(
              onBackClick = {navController.popBackStack()},
              onSubmitClick = { submission ->
                navController.stashSubmission("filteredSubmission", submission)
                navController.navigate("confirmation/filteredSubmission")
              },
              onHomeClick = {navController.navigate("home")},
              onRecordsClick = {navController.navigate("records")},
              onGraphsClick = { navController.navigate("graphs") },
              onProfileClick = { navController.navigate("plant_configuration") },
              dataViewModel = dataViewModel

            )
          }

          //plant flow route
          composable("plant_flow"){
            PlantFlow(
                dataViewModel = dataViewModel,
                onBackClick = { navController.popBackStack() },
                onSubmitClick = { value ->
                    recordViewModel.savePlantFlow(value)
                    navController.popBackStack()
                },
                onHomeClick = { navController.navigate("home") },
                onRecordsClick = { navController.navigate("records") },
                onGraphsClick = { navController.navigate("graphs") },
                onProfileClick = { navController.navigate("plant_configuration") }
            )
          }

          //raw water route
          composable("raw_water") {
            val dataViewModel: DataViewModel = viewModel()
            RawWater(
              dataViewModel = dataViewModel,
              onBackClick = { navController.popBackStack() },
              onSubmitClick = { submission ->
                navController.stashSubmission("rawWaterSubmission", submission)
                navController.navigate("confirmation/rawWaterSubmission")
              },
              onHomeClick = { navController.navigate("home") },
              onRecordsClick = { navController.navigate("records") },
              onGraphsClick = { navController.navigate("graphs") },
              onProfileClick = { navController.navigate("plant_configuration") }
            )
          }

          //coagulant route
          composable("coagulant"){
            Coagulant(
              onBackClick = {navController.popBackStack()},
              onSubmitClick = { submission ->
                navController.currentBackStackEntry
                  ?.savedStateHandle
                  ?.set("coagulantSubmission", submission)
                navController.navigate("confirmation") },
              onHomeClick = {navController.navigate("home")},
              onRecordsClick = {navController.navigate("records")},
              onGraphsClick = { navController.navigate("graphs") },
              onProfileClick = { navController.navigate("plant_configuration") },
              dataViewModel = dataViewModel
            )
          }

          // confirmation route
          composable("confirmation") {

            val submission =
              navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<CoagulantSubmission>("coagulantSubmission")

            if (submission != null) {
              CoagulantConfirmScreen(
                date = submission.date,
                chemicalType = submission.chemicalType,
                sliderPosition = submission.sliderPosition,
                inflowRate = submission.inflowRate,
                startVolume = submission.startVolume,
                endVolume = submission.endVolume,
                timeElapsed = submission.timeElapsed,
                chemicalDose = submission.chemicalDose,
                chemicalFlowRate = submission.chemicalFlowRate,

                onBackClick = { navController.popBackStack() },

                onSubmitClick = {
                  println("CONFIRM CLICKED")

                  navController.currentBackStackEntry
                    ?.savedStateHandle
                    ?.set("coagulantSubmission", submission)

                  navController.navigate("submitted_confirm")
                },

                onHomeClick = { navController.navigate("home") },
                onGraphsClick = { navController.navigate("graphs") },
                onRecordsClick = { navController.navigate("records") },
                onProfileClick = { navController.navigate("profile") }
              )
            }
          }

          //submitted confirm route
          composable("submitted_confirm") {

            val submission =
              navController.previousBackStackEntry
                ?.savedStateHandle
                ?.get<CoagulantSubmission>("coagulantSubmission")

            if (submission != null) {
              LaunchedEffect(Unit) {
                recordViewModel.saveCoagulant(
                  sliderPosition = submission.sliderPosition,
                  newSliderPos = 0f,
                  inflowRate = submission.inflowRate,
                  startVolume = submission.startVolume,
                  endVolume = submission.endVolume,
                  timeElapsed = submission.timeElapsed,
                  sliderPosOverDose = 0f,
                  chemicalFlowRate = submission.chemicalFlowRate
                )
              }
              SubmittedConfirmScreen(
                date = submission.date,
                time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")),
                chemicalType = submission.chemicalType,
                sliderPosition = submission.sliderPosition,
                inflowRate = submission.inflowRate,
                startVolume = submission.startVolume,
                endVolume = submission.endVolume,
                timeElapsed = submission.timeElapsed,
                chemicalDose = submission.chemicalDose,
                chemicalFlowRate = submission.chemicalFlowRate,
                onBackClick = { navController.popBackStack() },
                onHomeClick = { navController.navigate("home") },
                onGraphsClick = { navController.navigate("graphs") },
                onRecordsClick = { navController.navigate("records") },
                onProfileClick = { navController.navigate("profile") }
              )
            }
          }

          //plant configuration route
          composable("plant_configuration") {
            PlantConfiguration(
                onBackClick = { navController.popBackStack() },

            )
          }

          //plant configuration other route
          composable("plant_configuration_other"){
            PlantConfigurationOther({})
          }

          //create parameter route
          composable("create_parameter") {
            CreateParameter()
          }

          //plant configuration confirm route
          composable("plant_configuration_confirm") {
            PlantConfigurationConfirm({})
          }

          // plant confirmation confirm route for pages other than coagulant. {key} depends
          // on what is submitted from other composables.
          composable(
            "confirmation/{key}",
            arguments = listOf(navArgument("key") { type = NavType.StringType })
          ) { backStackEntry ->
            val key = backStackEntry.arguments?.getString("key") ?: return@composable
            val submission = navController.previousBackStackEntry?.resolveSubmission(key)
            if (submission != null) {
              ConfirmScreen(
                submission = submission,
                onBackClick = { navController.popBackStack() },
                onSubmitClick = {
                  navController.stashSubmission(key, submission)
                  navController.navigate("submitted_confirm/$key")
                },
                onHomeClick = { navController.navigate("home") },
                onGraphsClick = { navController.navigate("graphs") },
                onRecordsClick = { navController.navigate("records") },
                onProfileClick = { navController.navigate("profile") }
              )
            }
          }

          // plant submitted confirm route for pages other than coagulant. {key} is passed from
          // confirmation/{key}
          composable(
            "submitted_confirm/{key}",
            arguments = listOf(navArgument("key") { type = NavType.StringType })
          ) { backStackEntry ->
            val key = backStackEntry.arguments?.getString("key") ?: return@composable
            val submission = navController.previousBackStackEntry?.resolveSubmission(key)

            if (submission != null) {
              LaunchedEffect(submission) {
                when (submission) {
                  is RawWaterSubmission  -> recordViewModel.saveRawWater(submission.toRecord().rawWater)
                  is FilteredSubmission  -> recordViewModel.saveFilteredWater(submission.toRecord().filteredWater)
                  is ClarifiedSubmission -> recordViewModel.saveClarifiedWater(submission.toRecord().clarifiedWater)
                  else -> null
                }

              }

              SubmittedConfirmScreen(
                submission = submission,
                time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")),
                onBackClick = { navController.popBackStack() },
                onHomeClick = { navController.navigate("home") },
                onGraphsClick = { navController.navigate("graphs") },
                onRecordsClick = { navController.navigate("records") },
                onProfileClick = { navController.navigate("plant_configuration") }
              )
            }
          }
        }
      }
    }
  }
}

