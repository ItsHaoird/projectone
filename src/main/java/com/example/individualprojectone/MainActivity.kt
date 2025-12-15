package com.example.individualprojectone

import android.content.Context
import android.os.Bundle
import android.util.Patterns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay

// store user data

class UserStore(context: Context) { //store user data
    private val prefs = context.getSharedPreferences("user_store", Context.MODE_PRIVATE)

    fun saveUser(user: User) { //save data input from user data
        prefs.edit()
            .putString("firstName", user.firstName)
            .putString("familyName", user.familyName)
            .putString("dob", user.dob)
            .putString("email", user.email)
            .putString("password", user.password)
            .apply()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                val store = remember { UserStore(this) }

                NavHost(navController = navController, startDestination = "splash") {
                    composable("splash") { SplashScreen(navController) }
                    composable("choice") { ChoiceScreen(navController) }
                    composable("register") { RegisterScreen(navController, store) }
                }
            }
        }
    }
}

@Composable
fun SplashScreen(navController: NavController) { //create splash screen
    LaunchedEffect(Unit) {
        delay(1500)
        navController.navigate("choice") {
            popUpTo("splash") { inclusive = true }
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // add app logo
            Image(
                painter = painterResource(id = R.drawable.logo_foreground),
                contentDescription = "Logo",
                modifier = Modifier.size(180.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text("My App", style = MaterialTheme.typography.headlineMedium)
        }
    }
}

// login/register screen
@Composable
fun ChoiceScreen(navController: NavController) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Welcome", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(24.dp))

            Button( //log in button
                onClick = {
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Log In")
            }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = { navController.navigate("register") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Register")
            }
        }
    }
}

// check if valid
private fun isNameValid(name: String): Boolean {
    val t = name.trim()
    return t.length in 3..30
}

private fun isValidEmail(email: String): Boolean {
    return Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
}

// register screen
@Composable
fun RegisterScreen(navController: NavController, store: UserStore) {
    var firstName by remember { mutableStateOf("") }
    var familyName by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") } // keep as text for now (e.g., 01/31/2000)
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var showDialog by remember { mutableStateOf(false) }
    var dialogMsg by remember { mutableStateOf("") }

    fun error(msg: String) {
        dialogMsg = msg
        showDialog = true
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = { TextButton(onClick = { showDialog = false }) { Text("OK") } },
            title = { Text("Registration Error") },
            text = { Text(dialogMsg) }
        )
    }

    Surface(modifier = Modifier.fillMaxSize()) { //create text fields for each input
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Text("Register", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text("First Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = familyName,
                onValueChange = { familyName = it },
                label = { Text("Family Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = dob,
                onValueChange = { dob = it },
                label = { Text("Date of Birth (MM/DD/YYYY)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    // check if any fields are empty
                    if (firstName.trim().isEmpty() ||
                        familyName.trim().isEmpty() ||
                        dob.trim().isEmpty() ||
                        email.trim().isEmpty() ||
                        password.isEmpty()
                    ) {
                        error("Fill out all info")
                        return@Button
                    }

                    // Name is within length
                    if (!isNameValid(firstName)) {
                        error("Name must be 3 to 30 characters.")
                        return@Button
                    }
                    if (!isNameValid(familyName)) {
                        error("Name must be 3 to 30 characters.")
                        return@Button
                    }

                    // validate email
                    if (!isValidEmail(email)) {
                        error("Enter a valid email.")
                        return@Button
                    }

                    // Save user info
                    store.saveUser(
                        User(
                            firstName = firstName.trim(),
                            familyName = familyName.trim(),
                            dob = dob.trim(),
                            email = email.trim(),
                            password = password
                        )
                    )

                    // Return to previous screen after success
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Register")
            }

            Spacer(Modifier.height(12.dp))

            TextButton(onClick = { navController.popBackStack() }) {
                Text("Cancel")
            }
        }
    }
}
