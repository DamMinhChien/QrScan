@file:Suppress("MatchingDeclarationName", "Filename") // Tạm: Task 3 thay thân hàm

package com.damminhchien.qrscan.payload

enum class WifiSecurity { Open, Wpa, Wep }

// TODO(Task 3): thay thân hàm bằng bộ phân tích chuỗi `WIFI:T:...;S:...;P:...;H:...;;`.
@Suppress("UnusedParameter", "UNUSED_PARAMETER", "FunctionOnlyReturningConstant") // Tạm: Task 3 thay thân hàm
fun parseWifi(raw: String): ScanPayload.Wifi? = null
