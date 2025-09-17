package com.example.firstpersonalapp.ui.screen

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.example.firstpersonalapp.ui.SupabaseManager
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

enum class Role(val displayName: String, val value: String) {
    ADMIN("관리자", "1"),
    WORKER("작업자", "2")
}

@Composable
fun SignUpScreen(
    navController: NavController
) {
    var showSignUpDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("회원가입", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { showSignUpDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("이메일로 회원가입")
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = { navController.navigate("login") }) {
            Text("이미 계정이 있으신가요? 로그인")
        }

        if (isLoading) {
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator()
        }

        errorMessage?.let {
            Spacer(modifier = Modifier.height(16.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }
    }

    if (showSignUpDialog) {
        AddSignUpDialog(
            onDismiss = { showSignUpDialog = false },
            onConfirm = { email, password, role ->
                isLoading = true
                errorMessage = null
                scope.launch {
                    try {
                        SupabaseManager.supabase.auth.signUpWith(Email) {
                            this.email = email
                            this.password = password
                            data = buildJsonObject {
                                put("role_id", role.value)
                            }
                        }
                        showSignUpDialog = false
                        navController.popBackStack()
                    } catch (e: Exception) {
                        errorMessage = e.localizedMessage ?: "알 수 없는 오류가 발생했습니다."
                    } finally {
                        isLoading = false
                    }
                }
            }
        )
    }
}


@Composable
fun AddSignUpDialog(onDismiss: () -> Unit, onConfirm: (String, String, Role) -> Unit) {
    var step by remember { mutableStateOf(1) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(Role.WORKER) }
    var showAgreementDialog by remember { mutableStateOf(false) }
    var selectedAgreement by remember { mutableStateOf<AgreementItem?>(null) }


    val agreementStates = remember {
        mutableStateMapOf<AgreementItem, Boolean>().apply {
            AgreementItem.values().forEach { item ->
                this[item] = false
            }
        }
    }

    val isNextButtonEnabled by remember {
        derivedStateOf {
            AgreementItem.values().all { item ->
                !item.isRequired || agreementStates[item] == true
            }
        }
    }

    val allAgreed by remember {
        derivedStateOf {
            agreementStates.values.all { it }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(text = "회원가입", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(20.dp))

                if (step == 1) {
                    AgreementContent(
                        agreementStates = agreementStates,
                        allAgreed = allAgreed,
                        onAgreementChange = { item, isChecked ->
                            agreementStates[item] = isChecked
                        },
                        onSelectAll = { isChecked ->
                            agreementStates.keys.forEach {
                                agreementStates[it] = isChecked
                            }
                        },
                        onViewAgreement = {
                            selectedAgreement = it
                            showAgreementDialog = true
                        }
                    )
                } else {
                    EmailPasswordContent(
                        email = email,
                        onEmailChange = { email = it },
                        password = password,
                        onPasswordChange = { password = it },
                        selectedRole = selectedRole,
                        onRoleChange = { selectedRole = it }
                    )
                }

                Spacer(Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("취소")
                    }
                    Spacer(Modifier.width(8.dp))
                    if (step == 1) {
                        Button(onClick = { step = 2 }, enabled = isNextButtonEnabled) {
                            Text("다음")
                        }
                    } else {
                        Button(onClick = { onConfirm(email, password, selectedRole) }, enabled = email.isNotBlank() && password.isNotBlank()) {
                            Text("가입")
                        }
                    }
                }
            }
        }
    }
    if (showAgreementDialog) {
        selectedAgreement?.let {
            AgreementDialog(
                item = it,
                onDismiss = { showAgreementDialog = false }
            )
        }
    }
}

@Composable
fun AgreementContent(
    agreementStates: Map<AgreementItem, Boolean>,
    allAgreed: Boolean,
    onAgreementChange: (AgreementItem, Boolean) -> Unit,
    onSelectAll: (Boolean) -> Unit,
    onViewAgreement: (AgreementItem) -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                .border(
                    width = 1.dp,
                    color = Color.LightGray,
                    shape = MaterialTheme.shapes.small
                )
                .padding(horizontal = 8.dp, vertical = 12.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { onSelectAll(!allAgreed) }
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = allAgreed,
                onCheckedChange = onSelectAll
            )
            Text(
                text = "모두 동의합니다 (선택 정보 포함)",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        LazyColumn(
            modifier = Modifier.heightIn(max = 200.dp)
        ) {
            items(AgreementItem.values()) { item ->
                AgreementRow(
                    item = item,
                    isChecked = agreementStates[item] ?: false,
                    onCheckedChange = { isChecked ->
                        onAgreementChange(item, isChecked)
                    },
                    onViewClick = { onViewAgreement(item) }
                )
            }
        }
    }
}


@Composable
fun EmailPasswordContent(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    selectedRole: Role,
    onRoleChange: (Role) -> Unit
) {
    Column {
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("이메일") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("비밀번호") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text("역할 선택", style = MaterialTheme.typography.bodyLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Role.values().forEach { role ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { onRoleChange(role) }
                        .padding(end = 16.dp)
                ) {
                    RadioButton(
                        selected = (role == selectedRole),
                        onClick = { onRoleChange(role) }
                    )
                    Text(
                        text = role.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
        }
    }
}

enum class AgreementItem(val title: String, val isRequired: Boolean) {
    AGE_CONFIRMATION("만 14세 이상입니다", true),
    TERMS_OF_SERVICE("서비스 이용약관", true),
    PRIVACY_POLICY("개인정보 수집 및 이용에 대한 안내", true),
    MARKETING_OPT_IN("맞춤 정보 수신 동의", false);

    val content: String
        get() = when (this) {
            AGE_CONFIRMATION -> "만 14세 이상임을 확인합니다.\n" +
                    "해당 정보는 저장되지 않으며, 만 14세 미만 가입금지 확인 용도로만 사용하고 있습니다.\n" +
                    "(만 14세 미만은 회원가입이 불가능합니다.)"
            TERMS_OF_SERVICE -> "서비스 이용약관 내용입니다. 제 1 조 (목적)\n" +
                    "\n" +
                    "본 약관은 운영하는 홈페이지의 제반 서비스의 이용과 절차 등에 관하여 사이트와 회원 사이의 이용관계를 규정함을 목적으로 합니다.\n" +
                    "\n" +
                    "제 2 조 (용어의 정의)\n" +
                    "\n" +
                    "이 약관에서 사용하는 용어의 정의는 다음과 같습니다.\n" +
                    "① 회원 : 사이트와 서비스 이용계약을 체결하여 이용자 아이디(ID)를 부여받은 개인을 말합니다.\n" +
                    "② 신청자 : 회원가입을 신청하는 개인을 말합니다.\n" +
                    "③ 아이디(ID) : 회원의 식별과 서비스 이용을 위하여 회원이 정하고 사이트가 승인하는 문자와 숫자의 조합을 말합니다.\n" +
                    "④ 비밀번호 : 회원이 부여 받은 아이디(ID)와 일치된 회원임을 확인하고, 회원 자신의 비밀을 보호하기 위하여 회원이 정한 문자와 숫자의 조합을 말합니다.\n" +
                    "⑤ 탈퇴(해지) : 사이트 또는 회원이 서비스 이용계약을 취소하는 것을 말합니다.\n" +
                    "⑥ 제재 : 사이트에 의해 서비스 이용 제한 받은 행위를 말합니다.\n" +
                    "\n" +
                    "제 3 조 (약관의 효력 및 변경)\n" +
                    "\n" +
                    "① 이 약관은 서비스 화면이나 기타의 방법으로 이용신청자에게 공지함으로써 효력을 발생합니다.\n" +
                    "② 사이트는 이 약관의 내용을 변경할 수 있으며, 변경된 약관은 제1항과 같은 방법으로 공지 또는 통지함으로써 효력을 발생합니다.\n" +
                    "\n" +
                    "제 4 조 (이용계약의 성립)\n" +
                    "\n" +
                    "① 이용계약은 회원이 되고자 하는 자(이하 “신청자”)가 이용약관 하단의 동의 버튼을 누르면 이 약관에 동의하는 것으로 간주합니다.\n" +
                    "② 서비스 이용 신청자가 이용약관 동의 후 사이트가 이용 신청에 대하여 승낙함으로써 이용계약이 성립됩니다.\n" +
                    "\n" +
                    "제 6 조 (이용신청의 승낙)\n" +
                    "\n" +
                    "① 사이트는 신청자에 대하여 제2항, 제3항의 경우를 예외로 하여 서비스 이용신청을 승낙합니다.\n" +
                    "② 사이트는 다음 각 호의 1에 해당하는 경우에 그 신청에 대한 승낙 제한사유가 해소될 때까지 승낙을 유보할 수 있습니다.\n" +
                    "가. 서비스 관련 설비에 여유가 없는 경우\n" +
                    "나. 기술상 지장이 있는 경우\n" +
                    "다. 기타 사이트가 필요하다고 인정되는 경우\n" +
                    "③ 사이트는 신청자가 다음 각 호의 1에 해당하는 경우에는 승낙을 거부할 수 있습니다.\n" +
                    "가. 다른 개인(사이트)의 명의를 사용하여 신청한 경우\n" +
                    "나. 이용자 정보를 허위로 기재하여 신청한 경우\n" +
                    "다. 사회의 안녕질서 또는 미풍양속을 저해할 목적으로 신청한 경우\n" +
                    "라. 이용신청자가 이전에 회원의 이용규칙, 주의사항을 위반하여 제재를 받거나 서비스 이용이 중단된 적이 있는 경우, 단, 사이트의 회원 재가입 승낙을 얻은 경우에는 예외로 함.\n" +
                    "마. 이용신청자의 귀책사유로 승인이 불가능하거나 기타 규정한 제반 사항을 위반하여 신청한 경우\n" +
                    "바. 기타 사이트 소정의 이용신청요건을 충족하지 못하는 경우\n" +
                    "\n" +
                    "제 7 조 (회원정보의 변경)\n" +
                    "\n" +
                    "① 회원은 이용 신청 시에 기재했던 회원정보가 변경되었을 경우에는 온라인으로 수정하여야 하며, 변경하지 않음으로 인하여 발생되는 모든 문제의 책임은 회원에게 있습니다.\n" +
                    "② 신청 시 기재했던 정보가 잘못 기재되었다고 확인된 경우에는 관리자에 의해 변경될 수 있습니다.\n" +
                    "\n" +
                    "제 8 조 (사이트의 의무)\n" +
                    "\n" +
                    "① 사이트는 회원에게 각 호의 서비스를 제공합니다.\n" +
                    "가. 신규서비스와 도메인 정보에 대한 공지\n" +
                    "나. 추가 도메인 등록 시 개인정보 자동 입력\n" +
                    "다. 도메인 등록, 관리를 위한 각종 부가서비스\n" +
                    "라. 전국 건설업 현장 현황에 대한 정보 제공\n" +
                    "마. 전국 건설업 현장 소식 및 공지사항, 동영상 등의 게시물 게시\n" +
                    "바. 이용신청 서비스 제공\n" +
                    "② 사이트는 서비스 제공과 관련하여 취득한 회원의 개인정보를 회원의 동의 없이 타인에게 누설, 공개 또는 배포할 수 없으며, 서비스관련 업무 이외의 상업적 목적으로 사용할 수 없습니다. 단, 다음 각 호의 1에 해당하는 경우는 예외입니다.\n" +
                    "가. 전기통신기본법 등 법률의 규정에 의해 국가기관의 요구가 있는 경우\n" +
                    "나. 범죄에 대한 수사상의 목적이 있거나 정보통신윤리위원회의 요청이 있는 경우\n" +
                    "다. 기타 관계법령에서 정한 절차에 따른 요청이 있는 경우\n" +
                    "③ 사이트는 이 약관에서 정한 바에 따라 지속적, 안정적으로 서비스를 제공하는데 최선의 노력을 합니다.\n" +
                    "\n" +
                    "제 9 조 (회원의 의무)\n" +
                    "\n" +
                    "① 회원은 서비스 이용 시 다음 각 호의 행위를 하지 않아야 합니다.\n" +
                    "가. 다른 회원의 ID를 부정하게 사용하는 행위\n" +
                    "나. 서비스에서 얻은 정보를 사이트의 사전승낙 없이 회원의 이용 이외의 목적으로 복제하거나 이를 변경, 출판 및 방송 등에 사용하거나 타인에게 제공하는 행위\n" +
                    "다. 사이트의 저작권, 타인의 저작권 등 기타 권리를 침해하는 행위\n" +
                    "라. 공공질서 및 미풍양속에 위반되는 내용의 정보, 문장, 도형 등을 타인에게 유포하는 행위\n" +
                    "마. 범죄와 결부된다고 객관적으로 판단되는 행위\n" +
                    "바. 기타 관계법령에 위배되는 행위\n" +
                    "사. 각 이용규칙을 위반하는 행위\n" +
                    "② 회원은 관계법령, 이 약관에서 규정하는 사항, 서비스 이용 안내 및 주의 사항을 준수하여야 합니다.\n" +
                    "③ 회원은 내용별로 사이트가 서비스 공지사항에 게시하거나 별도로 공지한 이용 제한 사항을 준수하여야 합니다.\n" +
                    "\n" +
                    "제 10 조 (회원 아이디(ID)와 비밀번호 관리에 대한 회원의 의무)\n" +
                    "\n" +
                    "① 아이디(ID)와 비밀번호에 대한 모든 관리는 회원에게 책임이 있습니다. 회원에게 부여된 아이디(ID)와 비밀번호의 관리소홀, 부정사용에 의하여 발생하는 모든 결과에 대한 전적인 책임은 회원에게 있습니다.\n" +
                    "② 자신의 아이디(ID)가 부정하게 사용된 경우 또는 기타 보안 위반에 대하여, 회원은 반드시 사이트에 그 사실을 통보해야 합니다.\n" +
                    "\n" +
                    "제 11 조 (서비스 이용제한 및 정지)\n" +
                    "\n" +
                    "① 전시, 사변, 천재지변 또는 이에 준하는 국가비상사태가 발생하거나 발생할 우려가 있는 경우에는 서비스의 전부 또는 일부를 정지할 수 있습니다.\n" +
                    "② 홈페이지의 서비스 제공에 사용되는 설비에 장애가 발생하거나 그 밖에 부득이한 사정이 있는 경우 서비스의 전부 또는 일부를 제한하거나 정지할 수 있습니다.\n" +
                    "③ 제1, 2항에 따른 서비스 중단의 경우에 최대 1주일 동안 홈페이지 ‘소식란’ 란에 이를 게시하여 개별통지를 대신할 수 있습니다.\n" +
                    "④ 회원이 본 약관 제 9조(회원의 의무)등 본 약관의 내용에 위배되는 행동을 한 것으로 확인되는 경우에는 서비스 사용이 제한 또는 중지될 수 있습니다.\n" +
                    "\n" +
                    "제 12 조 (정보의 변경)\n" +
                    "\n" +
                    "회원은 홈페이지의 회원정보 변경 서비스를 이용하여 주소, 비밀번호 등 고객정보 등을 변경할 수 있습니다.\n" +
                    "\n" +
                    "제 13 조 (이용계약 해지 등 탈퇴)\n" +
                    "\n" +
                    "회원은 전화 또는 온라인 등을 통해 해지(탈퇴) 신청을 거쳐 서비스 이용계약을 해지할 수 있으며, 해지(탈퇴) 신청을 접수한 당일부터 회원 서비스 이용이 제한됩니다.\n" +
                    "\n" +
                    "제 14 조 (면책조항)\n" +
                    "\n" +
                    "① 회원이 사이트 서비스로부터 기대하였던 이익을 충분하게 얻지 못한 경우, 또는 서비스에 등록된 제반 자료를 자의적으로 활용하여 발생하는 손해 등에 대해서는 사이트 책임이 면제됩니다.\n" +
                    "② 회원의 귀책사유나 제3자의 고의로 인하여 서비스에 장애가 발생하거나 회원의 데이터가 훼손된 경우에는 사이트 책임이 면제됩니다.\n" +
                    "\n" +
                    "제 15 조 (관할법원)\n" +
                    "\n" +
                    "서비스와 관련하여 사이트와 회원 간에 분쟁이 발생할 경우 면접교섭센터 소재지를 관할하는 법원을 관할법원으로 합니다."
            PRIVACY_POLICY -> "개인정보 수집 및 이용에 대한 안내 내용입니다. 1. 개인정보의 수집 및 이용 목적(개인정보보호법 제15조)\n" +
                    "\n" +
                    "개인정보 보호법, 법원 개인정보 보호에 관한 규칙 등에서 정하는 소관 업무의 수행을 위하여 다음과 같이 개인정보를 수집 및 이용할 수 있습니다. 수집된 개인정보는 정해진 목적 이외의 용도로는 활용되지 않으며, 수집 목적이 변경될 경우 사전에 이를 알려드리고 동의를 받을 예정입니다.\n" +
                    "가. 이용신청 서비스 제공\n" +
                    "이용신청서에 포함된 개인정보는 신청의 접수·처리 등 소관 업무 수행을 위해 각 법원에서 이용할 수 있습니다. 각 법원에는 법령에 따라 행정권한이 있거나 행정권한을 위임 또는 위탁받은 법인·단체 또는 그 기관이나 개인이 포함됩니다(민원 처리에 관한 법률 제2조제3호)\n" +
                    "나. 타 행정·공공기관 시스템 이용\n" +
                    "민원의 전자적 처리를 위하여 법원 내부 타 시스템과의 연계 및 이용 시 개인정보를 이용할 수 있습니다.\n" +
                    "\n" +
                    "2. 수집하는 개인정보의 항목(개인정보보호법 제15조, 제16조)\n" +
                    "\n" +
                    "가. 회원가입 - 필수항목 : ID, 비밀번호, 회원 성명, 생년월일, 성별, 휴대폰 번호, 이메일, 본인확인 개인식별키, 우편번호, 상세 주소지\n" +
                    "나. 이용신청 - 필수항목 : 회원ID, 신청인 성명, 신청인 생년월일, 신청인 휴대폰 번호, 면접 요청 자녀 성명, 면접 요청 자녀 생년월일, 면접 요청 자녀 성별\n" +
                    "다. 제재정보 - 필수항목 : 대상자 본인확인 개인식별키, 제재사유\n" +
                    "\n" +
                    "3. 개인정보의 보유 및 이용기간(공공기록물 관리에 관한 법률 시행령 제26조)\n" +
                    "\n" +
                    "원칙적으로 개인정보 보존기간이 경과하거나 처리목적이 달성된 경우에는 지체 없이 개인정보를 파기합니다.다만, 다른 법령에 따라 보존하여야 하는 경우에는 그러하지 않을 수 있습니다.\n" +
                    "가. 회원정보 : 탈퇴 시 즉시 파기\n" +
                    "나. 이용신청 : 탈퇴 시 즉시 파기(회원ID는 1년마다 익명화 처리)\n" +
                    "다. 제재정보 : 탈퇴 후 1년간 보관 (회원 성명, 생년월일, 개인식별키, 제재사유, 제재사유 횟수)\n" +
                    "\n" +
                    "4. 동의를 거부할 권리가 있다는 사실 및 동의 거부에 따른 불이익 내용(개인정보보호법 제16조)\n" +
                    "\n" +
                    "이용 신청 시 수집하는 필요 최소한의 정보 외의 개인정보 수집에 동의를 거부할 권리가 있으나, 최소한의 개인정보 수집동의를 거부할 경우에는 이용 신청 서비스가 제한됩니다."
            MARKETING_OPT_IN -> "맞춤 정보 수신 동의 내용입니다. 서비스와 관련된 소식, 고객 혜택 등 다양한 정보를 제공합니다."
        }
}

@Composable
fun AgreementRow(
    item: AgreementItem,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onViewClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Checkbox(
            checked = isChecked,
            onCheckedChange = onCheckedChange
        )
        Text(
            text = if (item.isRequired) "(필수) ${item.title}" else "(선택) ${item.title}",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = onViewClick) {
            Text("보기")
        }
    }
}

@Composable
fun AgreementDialog(item: AgreementItem, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(text = item.title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(20.dp))
                Box(modifier = Modifier
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState())
                ) {
                    Text(text = item.content, style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("닫기")
                    }
                }
            }
        }
    }
}