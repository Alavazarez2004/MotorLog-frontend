package com.universidad.motorlog.presentation.acceso

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.universidad.motorlog.data.local.SessionManager
import com.universidad.motorlog.navigation.Screen
import com.universidad.motorlog.presentation.components.PistonLoadingAnimation
import com.universidad.motorlog.ui.theme.*
import com.universidad.motorlog.util.BiometricAuthHelper
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.fragment.app.FragmentActivity

@Composable
fun LoginScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    sessionManager: SessionManager
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val uiState by authViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val bioAccounts by sessionManager.biometricAccountsFlow.collectAsState()

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            authViewModel.resetState()
            val loggedEmail = sessionManager.getActiveEmail() ?: email.trim().lowercase()
            val destino = if (!sessionManager.isBiometricEnabledFor(loggedEmail)) {
                Screen.Biometrics.route
            } else {
                Screen.Garage.route
            }
            navController.navigate(destino) {
                popUpTo(Screen.Welcome.route) { inclusive = true }
            }
        }
    }

    if (uiState is AuthUiState.Loading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MotorLogBackground),
            contentAlignment = Alignment.Center
        ) {
            PistonLoadingAnimation(message = "Validando credenciales...")
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MotorLogBackground)
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                }
                Text("ACCESO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MotorLogTextSecondary)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("De vuelta al garaje.", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MotorLogTextPrimary)
            Text("Entra para continuar con tus vehículos y su historial.", fontSize = 13.sp, color = MotorLogTextSecondary)

            Spacer(modifier = Modifier.height(28.dp))

            Text("Correo electrónico", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MotorLogTextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    if (uiState is AuthUiState.Error) authViewModel.resetState()
                },
                placeholder = { Text("ejemplo@correo.com", fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                trailingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = MotorLogTextSecondary) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MotorLogSurface,
                    unfocusedContainerColor = MotorLogSurface
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Contraseña", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MotorLogTextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    if (uiState is AuthUiState.Error) authViewModel.resetState()
                },
                placeholder = { Text("••••••••", fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val image = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(image, contentDescription = null, tint = MotorLogTextSecondary)
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MotorLogSurface,
                    unfocusedContainerColor = MotorLogSurface
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Olvidé mi contraseña",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MotorLogOrange,
                modifier = Modifier.clickable { navController.navigate(Screen.ForgotPassword.route) }
            )

            if (uiState is AuthUiState.Error) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = MotorLogError.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = (uiState as AuthUiState.Error).message,
                        color = MotorLogError,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { authViewModel.login(email, password) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MotorLogOrange)
            ) {
                Text("Iniciar sesión", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            if (bioAccounts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MotorLogSurface,
                    border = BorderStroke(1.dp, MotorLogBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "ACCESO RÁPIDO CON HUELLA",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MotorLogTextSecondary
                        )

                        bioAccounts.forEach { account ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        BiometricAuthHelper.showPrompt(
                                            activity = context as FragmentActivity,
                                            title = "Entrar como ${account.fullName}",
                                            subtitle = account.email,
                                            onSuccess = {
                                                authViewModel.login(account.email, account.savedPassword)
                                            },
                                            onError = { msg ->
                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.Fingerprint, contentDescription = null, tint = MotorLogOrange)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(account.fullName, color = MotorLogTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                        Text(account.email, color = MotorLogTextSecondary, fontSize = 11.sp)
                                    }
                                }

                                TextButton(
                                    onClick = { sessionManager.removeBiometricAccount(account.email) },
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Text("Quitar", fontSize = 11.sp, color = MotorLogTextSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("¿Primera vez en MotorLog? ", fontSize = 12.sp, color = MotorLogTextSecondary)
            Text(
                "Crear una cuenta",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MotorLogOrange,
                modifier = Modifier.clickable { navController.navigate(Screen.Register.route) }
            )
        }
    }
}