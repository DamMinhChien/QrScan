import SwiftUI

/// Phần chi tiết của thẻ kết quả, theo từng loại nội dung (tương đương PayloadDetailContent bên Android).
struct PayloadDetailView: View {
    let payload: Payload

    @State private var showPassword = false
    @State private var expanded = false

    private let truncateLimit = 200

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            switch payload {
            case .url(_, let url, let isSafeToOpen):
                Text(url).textSelection(.enabled)
                if !isSafeToOpen { WarningBanner(message: L("unsafe_link_warning")) }
            case .phone(_, let number):
                Text(number).textSelection(.enabled)
            case .email(_, let address, let subject, let body):
                Text(address).textSelection(.enabled)
                secondary(subject)
                secondary(body)
            case .sms(_, let number, let message):
                Text(number).textSelection(.enabled)
                secondary(message)
            case .geo(_, let lat, let lon):
                Text(verbatim: "\(lat), \(lon)").textSelection(.enabled)
            case .contact(_, let name, let phones, let emails):
                if let name { Text(name).font(.headline) }
                if !phones.isEmpty { Text(phones.joined(separator: "\n")) }
                if !emails.isEmpty { Text(emails.joined(separator: "\n")).foregroundColor(.secondary) }
            case .wifi(_, let ssid, let password, let security, _):
                wifiRows(ssid: ssid, password: password, security: security)
            case .vietQr(_, let info):
                vietQrRows(info)
            case .barcode(let raw, _):
                longText(raw)
            case .text(let raw):
                longText(raw)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    @ViewBuilder
    private func secondary(_ text: String?) -> some View {
        if let text { Text(text).font(.subheadline).foregroundColor(.secondary) }
    }

    @ViewBuilder
    private func wifiRows(ssid: String, password: String?, security: WifiAuth) -> some View {
        DetailRow(label: L("wifi_ssid"), value: ssid)
        DetailRow(label: L("wifi_security"), value: L(security.titleKey))
        if let password {
            HStack {
                DetailRow(label: L("wifi_password"), value: showPassword ? password : "••••••••")
                Button {
                    showPassword.toggle()
                } label: {
                    Image(systemName: showPassword ? "eye.slash" : "eye")
                }
                .accessibilityLabel(L("wifi_toggle_password"))
                .buttonStyle(.borderless)
            }
        }
    }

    @ViewBuilder
    private func vietQrRows(_ info: VietQrDetails) -> some View {
        DetailRow(label: L("bank_name"), value: info.bankName ?? info.bankBin)
        DetailRow(label: L("bank_account"), value: info.account)
        if let amount = info.amount {
            DetailRow(label: L("amount"), value: Payload.formatAmount(amount))
        }
        if let memo = info.memo {
            DetailRow(label: L("memo"), value: memo)
        }
        if !info.crcValid { WarningBanner(message: L("vietqr_crc_warning")) }
    }

    @ViewBuilder
    private func longText(_ raw: String) -> some View {
        let isLong = raw.count > truncateLimit
        Text(isLong && !expanded ? String(raw.prefix(truncateLimit)) + "..." : raw)
            .textSelection(.enabled)
        if isLong {
            Button(expanded ? L("show_less") : L("show_more")) { expanded.toggle() }
                .frame(maxWidth: .infinity, alignment: .trailing)
        }
    }
}

private struct DetailRow: View {
    let label: String
    let value: String

    var body: some View {
        HStack(alignment: .firstTextBaseline) {
            Text(label).font(.footnote).foregroundColor(.secondary)
            Spacer(minLength: 12)
            Text(value).multilineTextAlignment(.trailing).textSelection(.enabled)
        }
    }
}

struct WarningBanner: View {
    let message: String

    var body: some View {
        Label(message, systemImage: "exclamationmark.triangle.fill")
            .font(.subheadline)
            .foregroundColor(.red)
            .padding(12)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(Color.red.opacity(0.12), in: RoundedRectangle(cornerRadius: 8))
    }
}
