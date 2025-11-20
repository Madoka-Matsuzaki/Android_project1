package com.example.loggingactivity

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

//application: Applicationはアプリ起動時に最初に一回作られるやつ
//application: Application が 引数として ViewModel に渡されている
//中のコードではそれを application という名前で使える
class LoginViewModel (application: Application) : AndroidViewModel(application) {

    // SharedPreference を作成
    // Application が親で、SharedPreferences が子 （アプリがデータをちょっと保存できる “引き出し” みたいなもの）
    // SharedPreferencesとは、「キーと値を小さく保存できる辞書のようなデータストア」実態はアプリ内のXMLファイル（内部ストレージ）
    // Application → SharedPreferences を作る工場
    // getSharedPreferences() → 工場で作るためのボタン
    private val sharedPrefs = application.getSharedPreferences("login_prefs", Context.MODE_PRIVATE)

    // UI状態を持つ StateFlow(Mutable じゃない version)
    // LoginUiState()は、元々ある関数じゃなくて、自分で作った型の初期化
    private val _uiState = MutableStateFlow(LoginUiState()) //ViewModel が内部で持っている本体データ
    val uiState: StateFlow<LoginUiState> = _uiState

    init {
        //アプリ起動時に保存された username を読み込む
        val savedUsername = sharedPrefs.getString("username", "") ?: ""
        _uiState.value = _uiState.value.copy(
            userName = savedUsername,
            isLoggedIn = savedUsername.isNotEmpty()
        )
    }

    // ユーザー名変更
    //TextField に文字が入力される　→ onValueChange が呼ばれる → onUserNameChanged(newUserName) が呼ばれる
    fun onUserNameChanged(newUserName: String) {
        _uiState.value = _uiState.value.copy(
            userName = newUserName
        )
    }

    // パスワード変更
    fun onUserPasswordChanged(newPassword: String) {
        _uiState.value = _uiState.value.copy(
            password = newPassword
        )
    }

    // ログイン処理

    fun verifyLoginData(context: Context) {
        val user = _uiState.value.userName
        val pass = _uiState.value.password

        if (user == "admin" && pass == "password123") {

            // 保存(SharedPreferencesに username を書く)
            // SharedPreferencesは引き出し（保存場所）
            // ① SharedPreferences.edit() でペンを取得
            // ② putString や putInt で書き込み
            // ③ apply() で保存
            sharedPrefs.edit().putString("username", user).apply()

            _uiState.value = _uiState.value.copy(
                isLoggedIn = true,
                isError = false
            )

        } else {
            _uiState.value = _uiState.value.copy(
                isError = true
            )
        }
    }

    // ログアウト処理
    fun logout() {
        sharedPrefs.edit().remove("username").apply()

        // UI状態を初期値へ戻す
        _uiState.value = LoginUiState()
    }
}