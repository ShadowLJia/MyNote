package com.example.notepad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.notepad.ui.theme.NotePadTheme

/**
 * 隐私政策页面
 * Google Play上架必需
 */
class PrivacyPolicyActivity : ComponentActivity() {
    
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge()
        
        setContent {
            NotePadTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = { Text(stringResource(R.string.privacy_policy)) },
                                navigationIcon = {
                                    IconButton(onClick = { finish() }) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = stringResource(R.string.back)
                                        )
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    ) { paddingValues ->
                        Text(
                            text = """
                                隐私政策

                                最后更新日期：2024年1月

                                感谢您使用"记事本"应用。我们非常重视您的隐私保护，本隐私政策旨在向您说明我们如何收集、使用和保护您的信息。

                                1. 信息收集
                                本应用不会收集任何个人身份信息。所有笔记数据仅存储在您的设备本地，不会上传到任何服务器。

                                2. 数据存储
                                您的所有笔记内容均保存在您的设备本地存储中。我们不会将您的数据传输到任何外部服务器或第三方服务。

                                3. 权限使用
                                本应用不需要任何特殊权限即可正常运行。

                                4. 数据安全
                                我们采用行业标准的安全措施来保护您的数据安全。但由于本应用为本地存储，请您妥善保管您的设备。

                                5. 数据删除
                                您可以随时通过应用内的"设置"功能清除所有数据。卸载应用后，所有数据将被自动删除。

                                6. 儿童隐私
                                本应用适合所有年龄段用户使用，不会收集任何用户（包括儿童）的个人信息。

                                7. 政策更新
                                如本隐私政策有更新，我们会在应用内通知您。建议您定期查阅本政策。

                                8. 联系我们
                                如果您对本隐私政策有任何疑问，请通过以下方式联系我们：
                                邮箱：support@example.com

                                © 2024 NotePad. All rights reserved.
                            """.trimIndent(),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(paddingValues)
                                .padding(16.dp)
                                .verticalScroll(rememberScrollState())
                        )
                    }
                }
            }
        }
    }
}
