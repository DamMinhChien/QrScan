import SwiftUI

/// Các ô nhập theo loại mã đang chọn (Văn bản/Link, Wi-Fi, Danh bạ, VietQR cá nhân).
struct CreateFormFields: View {
    @Binding var draft: CreateDraft

    var body: some View {
        switch draft.kind {
        case .text: textFields
        case .wifi: wifiFields
        case .contact: contactFields
        case .vietQr: vietQrFields
        }
    }

    private var textFields: some View {
        Section {
            TextField(L("field_text"), text: $draft.text, axis: .vertical)
                .lineLimit(3...8)
                .textInputAutocapitalization(.never)
                .autocorrectionDisabled()
        }
    }

    private var wifiFields: some View {
        Section {
            TextField(L("wifi_ssid"), text: $draft.ssid)
                .textInputAutocapitalization(.never)
                .autocorrectionDisabled()
            Picker(L("wifi_security"), selection: $draft.wifiSecurity) {
                ForEach(WifiAuth.allCases, id: \.self) { Text(L($0.titleKey)).tag($0) }
            }
            if draft.wifiSecurity != .open {
                TextField(L("wifi_password"), text: $draft.wifiPassword)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
            }
            Toggle(L("field_hidden"), isOn: $draft.wifiHidden)
        }
    }

    private var contactFields: some View {
        Section {
            TextField(L("field_name"), text: $draft.contactName)
            TextField(L("field_phone"), text: $draft.contactPhone)
                .keyboardType(.phonePad)
            TextField(L("field_email"), text: $draft.contactEmail)
                .keyboardType(.emailAddress)
                .textInputAutocapitalization(.never)
                .autocorrectionDisabled()
        }
    }

    private var vietQrFields: some View {
        Section {
            TextField(L("field_bank_bin"), text: $draft.bankBin)
                .keyboardType(.numberPad)
            if draft.bankBin.count == CreateDraft.bankBinLength {
                Text(ContentBuilder.bankName(forBin: draft.bankBin) ?? L("bank_unknown"))
                    .font(.footnote)
                    .foregroundColor(.secondary)
            }
            TextField(L("bank_account"), text: $draft.account)
                .keyboardType(.asciiCapable)
                .textInputAutocapitalization(.never)
                .autocorrectionDisabled()
            TextField(L("field_amount_optional"), text: $draft.amount)
                .keyboardType(.numberPad)
            TextField(L("field_memo_optional"), text: $draft.memo)
        }
    }
}
