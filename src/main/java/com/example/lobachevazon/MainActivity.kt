package com.example.lobachevazon

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.util.Base64
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getDatabase(this)
        val userDao = db.userDao()

        val sharedPref = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val initialTheme = sharedPref.getBoolean("isDarkTheme", false)

        setContent {
            var isDarkTheme by remember { mutableStateOf(initialTheme) }
            LaunchedEffect(isDarkTheme) {
                sharedPref.edit().putBoolean("isDarkTheme", isDarkTheme).apply()
            }

            MaterialTheme(colorScheme = if (isDarkTheme) darkColorScheme() else lightColorScheme()) {
                App(userDao, isDarkTheme, onThemeChange = { isDarkTheme = it })
            }
        }
    }
}

@Composable
fun App(userDao: UserDao, isDarkTheme: Boolean, onThemeChange: (Boolean) -> Unit) {
    var currentScreen by remember { mutableStateOf("Login") }
    var currentUser by remember { mutableStateOf<User?>(null) }
    var viewedUser by remember { mutableStateOf<User?>(null) }

    when (currentScreen) {
        "Login" -> LoginScreen(
            userDao = userDao,
            onLoginSuccess = { user -> currentUser = user; currentScreen = "Menu" },
            onRegister = { currentScreen = "Registration" }
        )
        "Registration" -> RegistrationScreen(userDao, onBack = { currentScreen = "Login" })
        "Menu" -> MenuScreen(
            currentUser = currentUser,
            onStartGame = { currentScreen = "Game" },
            onProfile = { viewedUser = currentUser; currentScreen = "Profile" },
            onSettings = { currentScreen = "Settings" },
            onAdmin = { currentScreen = "Admin" },
            onExit = { currentScreen = "Login"; currentUser = null }
        )
        "Game" -> GameScreen(onBack = { currentScreen = "Menu" })
        "Admin" -> AdminScreen(userDao, onUserClick = { viewedUser = it; currentScreen = "Profile" }, onBack = { currentScreen = "Menu" })
        "Profile" -> ProfileScreen(userDao, currentUser, viewedUser, onBack = { currentScreen = if (viewedUser?.id == currentUser?.id) "Menu" else "Admin" })
        "Settings" -> SettingsScreen(isDarkTheme, onThemeChange, onBack = { currentScreen = "Menu" })
    }
}

// ---------------- ЭКРАНЫ ----------------

@Composable
fun LoginScreen(userDao: UserDao, onLoginSuccess: (User) -> Unit, onRegister: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var login by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("Вход", fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(value = login, onValueChange = { login = it }, label = { Text("Логин") }, modifier = Modifier.fillMaxWidth(0.9f))
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Пароль") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(0.9f))
        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading) {
            CircularProgressIndicator()
        } else {
            Button(
                onClick = {
                    scope.launch(Dispatchers.IO) {
                        delay(1500) // задержка
                        val user = userDao.login(login, password)
                        withContext(Dispatchers.Main) {
                            isLoading = false
                            if (user != null) {
                                Toast.makeText(context, "Успешный вход!", Toast.LENGTH_SHORT).show()
                                onLoginSuccess(user)
                            } else {
                                Toast.makeText(context, "Неверный логин или пароль", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    isLoading = true
                },
                modifier = Modifier.fillMaxWidth(0.7f).height(60.dp)
            ) { Text("Войти", fontSize = 18.sp) }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRegister, modifier = Modifier.fillMaxWidth(0.7f).height(60.dp)) { Text("Регистрация", fontSize = 18.sp) }
    }
}

// конвертация картинки в строку
fun Bitmap.toBase64(): String {
    val byteArrayOutputStream = ByteArrayOutputStream()
    compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
    return Base64.encodeToString(byteArrayOutputStream.toByteArray(), Base64.DEFAULT)
}

@Composable
fun RegistrationScreen(userDao: UserDao, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var login by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var fullName by rememberSaveable { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    var imageBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (!isGranted) Toast.makeText(context, "Нет разрешения на камеру", Toast.LENGTH_SHORT).show()
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        imageBitmap = bitmap
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("Регистрация", fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier.size(120.dp).clip(CircleShape).clickable {
                cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                cameraLauncher.launch(null)
            },
            contentAlignment = Alignment.Center
        ) {
            if (imageBitmap != null) {
                Image(bitmap = imageBitmap!!.asImageBitmap(), contentDescription = "Аватар", modifier = Modifier.size(120.dp).clip(CircleShape))
            } else {
                Surface(modifier = Modifier.size(120.dp), color = Color.Gray.copy(alpha = 0.3f), shape = CircleShape) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Text("Нажмите\nдля фото", textAlign = TextAlign.Center, fontSize = 14.sp)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(value = login, onValueChange = { login = it }, label = { Text("Логин") }, modifier = Modifier.fillMaxWidth(0.9f))
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Пароль") }, modifier = Modifier.fillMaxWidth(0.9f))
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("ФИО") }, modifier = Modifier.fillMaxWidth(0.9f))
        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading) {
            CircularProgressIndicator()
        } else {
            Button(
                onClick = {
                    if (login.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
                        Toast.makeText(context, "Заполните поля!", Toast.LENGTH_SHORT).show()
                    } else {
                        scope.launch(Dispatchers.IO) {
                            delay(1500)
                            val isFirstUser = userDao.getUserCount() == 0
                            val avatarString = imageBitmap?.toBase64()

                            val newUser = User(
                                login = login, password = password, fullName = fullName,
                                isAdmin = isFirstUser, avatarBase64 = avatarString
                            )
                            userDao.insertUser(newUser)

                            withContext(Dispatchers.Main) {
                                isLoading = false
                                Toast.makeText(context, "Зарегистрирован! (Админ: $isFirstUser)", Toast.LENGTH_LONG).show()
                                onBack()
                            }
                        }
                        isLoading = true
                    }
                },
                modifier = Modifier.fillMaxWidth(0.7f).height(60.dp)
            ) { Text("Зарегистрироваться", fontSize = 16.sp) }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth(0.7f).height(60.dp)) { Text("Назад", fontSize = 18.sp) }
    }
}

@Composable
fun MenuScreen(
    currentUser: User?,
    onStartGame: () -> Unit,
    onProfile: () -> Unit,
    onSettings: () -> Unit,
    onAdmin: () -> Unit,
    onExit: () -> Unit
) {
    // Логика поэтапного появления кнопок (из доп. задания)
    var currentStep by remember { mutableStateOf(1) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(2000)
        currentStep = 2 // Появляется Игра и Настройки

        delay(2000)
        if (currentUser?.isAdmin == true) {
            currentStep = 3 // Появляется Админ
            delay(2000)
            currentStep = 4 // Появляется Выход для админа
        } else {
            currentStep = 3 // Появляется Выход для обычного юзера
        }
        isLoading = false
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        Text("Меню", fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Text("Привет, ${currentUser?.fullName}", fontSize = 16.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(32.dp))

        // 1. Кнопка Профиль
        Button(onClick = onProfile, modifier = Modifier.fillMaxWidth(0.7f).height(80.dp)) {
            Text("Профиль", fontSize = 20.sp)
        }

        // 2. Кнопки Игра и Настройки
        if (currentStep >= 2) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onStartGame, modifier = Modifier.fillMaxWidth(0.7f).height(80.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9C27B0))) {
                Text("Игра", fontSize = 20.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onSettings, modifier = Modifier.fillMaxWidth(0.7f).height(80.dp)) {
                Text("Настройки", fontSize = 20.sp)
            }
        }

        // 3. Кнопка Администрирование
        if (currentStep >= 3 && currentUser?.isAdmin == true) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onAdmin, modifier = Modifier.fillMaxWidth(0.7f).height(80.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))) {
                Text("Администрирование", fontSize = 18.sp)
            }
        }

        // 4. Кнопка Выход
        if ((currentUser?.isAdmin == true && currentStep >= 4) || (currentUser?.isAdmin != true && currentStep >= 3)) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onExit, modifier = Modifier.fillMaxWidth(0.7f).height(80.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                Text("Выход", color = Color.White, fontSize = 20.sp)
            }
        }

        if (isLoading) {
            Spacer(modifier = Modifier.height(32.dp))
            CircularProgressIndicator(modifier = Modifier.size(50.dp))
        }
    }
}

//ИГРА

@Composable
fun GameScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var targetNumber by remember { mutableStateOf((1..100).random()) }
    var guess by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Угадайте число от 1 до 100") }
    var attempts by remember { mutableIntStateOf(0) }

    // звук
    val toneGenerator = remember { ToneGenerator(AudioManager.STREAM_MUSIC, 100) }

    fun playSound(isError: Boolean) {
        if (isError) {
            toneGenerator.startTone(ToneGenerator.TONE_PROP_NACK, 200) // Звук ошибки
        } else {
            toneGenerator.startTone(ToneGenerator.TONE_PROP_ACK, 500) // Звук победы
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Игра: Угадай число", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))

        Text(message, fontSize = 20.sp, color = Color.Blue, textAlign = TextAlign.Center)
        Text("Попыток: $attempts", fontSize = 16.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = guess,
            onValueChange = { if (it.length <= 3) guess = it },
            label = { Text("Ваше число") },
            modifier = Modifier.fillMaxWidth(0.7f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val guessInt = guess.toIntOrNull()
                if (guessInt == null) {
                    Toast.makeText(context, "Введите число!", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                attempts++
                when {
                    guessInt < targetNumber -> {
                        message = "Загаданное число БОЛЬШЕ"
                        playSound(true)
                    }
                    guessInt > targetNumber -> {
                        message = "Загаданное число МЕНЬШЕ"
                        playSound(true)
                    }
                    else -> {
                        message = "ВЫ УГАДАЛИ! Это было число $targetNumber."
                        playSound(false)
                    }
                }
                guess = ""
            },
            modifier = Modifier.fillMaxWidth(0.7f).height(60.dp)
        ) { Text("Проверить") }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                targetNumber = (1..100).random()
                attempts = 0
                message = "Угадайте число от 1 до 100"
                guess = ""
            },
            modifier = Modifier.fillMaxWidth(0.7f).height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
        ) { Text("Заново") }

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = onBack, modifier = Modifier.fillMaxWidth(0.7f).height(60.dp)) { Text("Назад в меню") }
    }
}

// ---------------- ОСТАЛЬНЫЕ ЭКРАНЫ ----------------

@Composable
fun AdminScreen(userDao: UserDao, onUserClick: (User) -> Unit, onBack: () -> Unit) {
    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            delay(1000)
            users = userDao.getAllUsers()
        }
        isLoading = false
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Все пользователи", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(users) { user ->
                    Row(modifier = Modifier.fillMaxWidth().clickable { onUserClick(user) }.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = user.fullName, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                        if (user.isAdmin) Text(text = "Админ", color = Color.Green, fontWeight = FontWeight.Bold)
                    }
                    Divider()
                }
            }
        }
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth(0.7f).align(Alignment.CenterHorizontally).height(60.dp)) { Text("Назад в меню") }
    }
}

@Composable
fun ProfileScreen(userDao: UserDao, currentUser: User?, viewedUser: User?, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val user = viewedUser ?: currentUser

    // Декодируем картинку из Base64
    val avatarBitmap = remember(user?.avatarBase64) {
        user?.avatarBase64?.let {
            try {
                val imageBytes = Base64.decode(it, 0)
                BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
            } catch (e: Exception) { null }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("Профиль", fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))

        if (avatarBitmap != null) {
            Image(bitmap = avatarBitmap.asImageBitmap(), contentDescription = "Аватар", modifier = Modifier.size(120.dp).clip(CircleShape))
        } else {
            Surface(modifier = Modifier.size(120.dp), color = Color.Gray.copy(alpha = 0.3f), shape = CircleShape) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) { Text("Нет фото") }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text("ФИО: ${user?.fullName}", fontSize = 20.sp)
        Text("Логин: ${user?.login}", fontSize = 20.sp)
        Text("Права: ${if (user?.isAdmin == true) "Администратор" else "Пользователь"}", fontSize = 20.sp)

        Spacer(modifier = Modifier.height(32.dp))

        if (currentUser?.isAdmin == true && user?.isAdmin == false) {
            Button(
                onClick = {
                    scope.launch(Dispatchers.IO) {
                        delay(1000)
                        userDao.updateUser(user!!.copy(isAdmin = true))
                        withContext(Dispatchers.Main) {
                            Toast.makeText(context, "Пользователь назначен администратором!", Toast.LENGTH_SHORT).show()
                            onBack()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(0.7f).height(60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
            ) { Text("Сделать администратором") }
            Spacer(modifier = Modifier.height(16.dp))
        }
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth(0.7f).height(60.dp)) { Text("Назад") }
    }
}

@Composable
fun SettingsScreen(isDarkTheme: Boolean, onThemeChange: (Boolean) -> Unit, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("Настройки", fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Темная тема", fontSize = 20.sp)
            Spacer(modifier = Modifier.width(16.dp))
            Switch(checked = isDarkTheme, onCheckedChange = { onThemeChange(it) })
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth(0.7f).height(60.dp)) { Text("Назад в меню") }
    }
}