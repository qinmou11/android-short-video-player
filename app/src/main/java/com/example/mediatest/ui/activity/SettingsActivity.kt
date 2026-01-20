package com.example.mediatest.ui.activity
import android.app.Activity
import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Box
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.mediatest.MainActivity
import com.example.mediatest.R

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val topBarColor = ContextCompat.getColor(this, R.color.white)
        setContent {
            SettingsScreen(onBackPressed = { finish() }, topBarColor = topBarColor)
        }
    }
}

@Composable
fun SettingsScreen(
    onBackPressed: () -> Unit,
    topBarColor: Int,
) {
    val context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设置", color = Color.Black) },
                modifier = Modifier.padding(0.dp),
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                    }
                },
                backgroundColor = Color(topBarColor),
                elevation = 0.dp,
            )
        },
        backgroundColor = Color(0xFFF5F5F5),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(it),
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            SettingItem(name = "账号与安全", showArrow = true)
            SettingItem(name = "隐私", showArrow = true)
            SettingItem(name = "通用", showArrow = true)
            SettingItem(name = "通知", showArrow = true)
            Spacer(modifier = Modifier.height(8.dp))
            SettingItem(name = "存储空间", showArrow = true)
            SettingItem(name = "流量播放提醒", isSwitch = true, isSwitchChecked = true)
            SettingItem(name = "清除缓存", showArrow = true)
            Spacer(modifier = Modifier.height(8.dp))
            SettingItem(name = "意见与反馈", showArrow = true)
            SettingItem(name = "帮助与支持", showArrow = true)
            SettingItem(name = "关于", showArrow = true)
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
            ) {
                Button(
                    onClick = { logoutUser(context) },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    colors =
                        ButtonDefaults.buttonColors(
                            backgroundColor = Color(0xFFF5F5F5),
                            contentColor = Color(0xFFFF4444),
                        ),
                ) {
                    Text("退出登录")
                }
            }
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
            ) {
                Text(
                    "版本 8.0.32",
                    modifier =
                        Modifier
                            .align(Alignment.Center)
                            .padding(top = 8.dp),
                    color = Color(0xFF999999),
                    fontSize = MaterialTheme.typography.caption.fontSize,
                )
            }
        }
    }
}

@Composable
fun SettingItem(
    name: String,
    showArrow: Boolean = false,
    isSwitch: Boolean = false,
    isSwitchChecked: Boolean = false,
    onClick: () -> Unit = {},
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed = interactionSource.collectIsPressedAsState()
    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(horizontal = 16.dp, vertical = 0.dp),
        elevation = 1.dp,
        backgroundColor = if (isPressed.value) Color(0xFFF5F5F5) else Color.White,
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                    ) { onClick() }
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(name, modifier = Modifier.weight(1f), color = Color.Black)
            if (isSwitch) {
                Switch(
                    checked = isSwitchChecked,
                    onCheckedChange = null,
                )
            } else if (showArrow) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Arrow", tint = Color(0xFFCCCCCC))
            }
        }
    }
    Divider(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = 16.dp),
        color = Color(0xFFF0F0F0),
        thickness = 0.8.dp,
    )
}

private fun logoutUser(context: Context) {
    val sharedPreferences = context.getSharedPreferences("MyPrefs", MODE_PRIVATE)
    val editor = sharedPreferences.edit()
    editor.putBoolean("isLoggedIn", false)
    editor.remove("token")
    editor.remove("userId")
    editor.apply()
    val intent = Intent(context, MainActivity::class.java)
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    context.startActivity(intent)
    (context as? Activity)?.finish()
}

@Preview(showBackground = true)
@Composable
fun PreviewSettingsScreen() {
    val exampleColor = 0xFFFFFFFF.toInt()
    SettingsScreen(onBackPressed = {}, topBarColor = exampleColor)
}
