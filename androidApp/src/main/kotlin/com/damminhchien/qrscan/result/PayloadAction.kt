package com.damminhchien.qrscan.result

import com.damminhchien.qrscan.payload.ScanPayload

enum class PayloadAction {
    Open,
    SearchWeb,
    Copy,
    CopyPassword,
    ConnectWifi,
    Call,
    Email,
    Sms,
    AddContact,
    OpenMap,
    CopyAccount,
    Share,
}

fun actionsFor(payload: ScanPayload): List<PayloadAction> = when (payload) {
    is ScanPayload.Url -> if (payload.isSafeToOpen) {
        listOf(PayloadAction.Open, PayloadAction.Copy, PayloadAction.Share)
    } else {
        listOf(PayloadAction.Copy, PayloadAction.Share)
    }

    is ScanPayload.Phone -> listOf(PayloadAction.Call, PayloadAction.Copy, PayloadAction.Share)
    is ScanPayload.Email -> listOf(PayloadAction.Email, PayloadAction.Copy, PayloadAction.Share)
    is ScanPayload.Sms -> listOf(PayloadAction.Sms, PayloadAction.Copy, PayloadAction.Share)
    is ScanPayload.Geo -> listOf(PayloadAction.OpenMap, PayloadAction.Copy, PayloadAction.Share)
    is ScanPayload.Contact -> listOf(PayloadAction.AddContact, PayloadAction.Copy, PayloadAction.Share)
    is ScanPayload.Wifi -> if (payload.password != null) {
        listOf(PayloadAction.ConnectWifi, PayloadAction.CopyPassword, PayloadAction.Copy, PayloadAction.Share)
    } else {
        listOf(PayloadAction.ConnectWifi, PayloadAction.Copy, PayloadAction.Share)
    }

    is ScanPayload.VietQr -> listOf(PayloadAction.CopyAccount, PayloadAction.Copy, PayloadAction.Share)
    is ScanPayload.Barcode -> listOf(PayloadAction.SearchWeb, PayloadAction.Copy, PayloadAction.Share)
    is ScanPayload.Text -> if (payload.raw.isNotBlank()) {
        listOf(PayloadAction.SearchWeb, PayloadAction.Copy, PayloadAction.Share)
    } else {
        listOf(PayloadAction.Copy, PayloadAction.Share)
    }
}
