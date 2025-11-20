package com.example.loggingactivity

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.loggingactivity.ui.theme.LoggingActivityTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.i("MainActivity", "onCreate called")

        enableEdgeToEdge()
        setContent {

            MainScreen()
        }
    }

    // 🔹 ライフサイクル関数たち
    override fun onStart() {
        super.onStart()
        Log.i("MainActivity", "onStart called")
    }

    override fun onResume() {
        super.onResume()
        Log.i("MainActivity", "onResume called")
    }

    override fun onPause() {
        super.onPause()
        Log.i("MainActivity", "onPause called")
    }

    override fun onStop() {
        super.onStop()
        Log.i("MainActivity", "onStop called")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.i("MainActivity", "onDestroy called")
    }
}

// ✅ MainScreenはMainActivityの外に書く！
@Composable
fun MainScreen() {
    //
    val viewModel: LoginViewModel = viewModel()
    // viewModel.uiState -> データ
    // collectAsState() → 「変化を観察する」
    //（ViewModel）が持っている状態（ユーザー名・ログインしたか）をずっと見続けて、変わったら画面を更新してね
    val uiState by viewModel.uiState.collectAsState()
    // 今の画面がどこか（コンテキスト）を教えて、ってこと。コンテキストはToast（ピッと出るメッセージ）とか SharedPreferences の保存
    val context = LocalContext.current

    LoggingActivityTheme {
        if (uiState.isLoggedIn) {
            LoggedInScreen(
                userName = uiState.userName,
                onLogout = {viewModel.logout()}
                 )
        } else {
            LoginScreen(
                uiState = uiState, //今持っている uiState の “中身” を渡している(呼び出し側)
                viewModel = viewModel,
                context
            )
        }
    }
}

@Composable
fun LoginScreen(
    uiState: LoginUiState, //uiState という名前で LoginUiState 型の情報を受け取る準備をしている(受け取り側)
    viewModel: LoginViewModel,
    context: Context
) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = "Button to call the dialog",
                modifier = Modifier.size(size = 100.dp).background(Color.White))
            Spacer(modifier = Modifier.height(20.dp))

            // var inputText by rememberSaveable { mutableStateOf(value = "") } // keep memory if screen changed
            TextField(
                value = uiState.userName,
                onValueChange = { input -> viewModel.onUserNameChanged(input)},
                label = { Text (text = "Username")},
            )
            Spacer(modifier = Modifier.height(20.dp))

            //var passwordText by rememberSaveable { mutableStateOf(value = "") }
            TextField(
                value = uiState.password,
                onValueChange = { input -> viewModel.onUserPasswordChanged(input)},
                label = { Text (text = "Password")},
                visualTransformation = PasswordVisualTransformation() // hide password
            )
            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    viewModel.verifyLoginData(context) }
            ) {
                Text(text = "Log in")
            }

        }

    }
}

@Composable
fun LoggedInScreen(userName: String, onLogout: () -> Unit) {
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { padding ->

        Column (
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Welcome, $userName!")

            Spacer(modifier = Modifier.height(30.dp))

            Button(onClick = {onLogout()}) {
                Text("Log out")
            }
        }
    }
}



// ✅ ComposableとPreviewのアノテーションは正確に書く！
@Composable
@Preview(showBackground = true)
fun ExamplePreview() {
    MainScreen()
}