import Contacts
import NetworkExtension
import SwiftUI
import UIKit

/// Danh bạ chờ người dùng xác nhận trong `CNContactViewController`.
struct ContactDraft: Identifiable {
    let id = UUID()
    let contact: CNMutableContact
}

/// Thực thi hành động của màn Kết quả (phần có tác dụng phụ). Việc chọn hành động ở PayloadActions.swift.
@MainActor
final class ActionRunner: ObservableObject {
    @Published var toast: String?
    @Published var contactDraft: ContactDraft?

    func perform(_ action: PayloadAction, payload: Payload) {
        switch (action, payload) {
        case (.open, .url(_, let url, let isSafeToOpen)):
            // Chặn lần nữa ở đây: link không an toàn không bao giờ được mở, dù UI có lỡ hiện nút.
            if isSafeToOpen { open(PayloadLinks.url(from: url)) }
        case (.copy, _):
            copy(payload.raw, toastKey: "toast_copied")
        case (.copyPassword, .wifi(_, _, let password?, _, _)):
            copy(password, toastKey: "toast_password_copied")
        case (.connectWifi, .wifi(_, let ssid, let password, let security, let hidden)):
            Task { await connectWifi(ssid: ssid, password: password, security: security, hidden: hidden) }
        case (.call, .phone(_, let number)):
            open(PayloadLinks.tel(number))
        case (.email, .email(_, let address, let subject, let body)):
            open(PayloadLinks.mail(address: address, subject: subject, body: body))
        case (.sms, .sms(_, let number, let message)):
            open(PayloadLinks.sms(number: number, message: message))
        case (.addContact, .contact(_, let name, let phones, let emails)):
            contactDraft = ContactDraft(contact: Self.makeContact(name: name, phones: phones, emails: emails))
        case (.openMap, .geo(_, let lat, let lon)):
            open(PayloadLinks.map(lat: lat, lon: lon))
        case (.copyAccount, .vietQr(_, let info)):
            copy(info.account, toastKey: "toast_account_copied")
        default:
            // `.share` do ShareLink trong ResultView xử lý; tổ hợp khác không có ý nghĩa.
            break
        }
    }

    /// `nil` (không dựng được URL) hoặc không có app mở được thì báo toast, không im lặng.
    private func open(_ url: URL?) {
        guard let url else {
            toast = L("toast_no_app")
            return
        }
        UIApplication.shared.open(url) { [weak self] opened in
            guard !opened else { return }
            Task { @MainActor [weak self] in self?.toast = L("toast_no_app") }
        }
    }

    private func copy(_ text: String, toastKey: String) {
        UIPasteboard.general.string = text
        toast = L(toastKey)
    }

    private static func makeContact(name: String?, phones: [String], emails: [String]) -> CNMutableContact {
        let contact = CNMutableContact()
        contact.givenName = name ?? ""
        contact.phoneNumbers = phones.map {
            CNLabeledValue(label: CNLabelPhoneNumberMobile, value: CNPhoneNumber(stringValue: $0))
        }
        contact.emailAddresses = emails.map {
            CNLabeledValue<NSString>(label: CNLabelHome, value: $0 as NSString)
        }
        return contact
    }

    /// NEHotspotConfiguration: kết nối hẳn tới mạng (cần entitlement HotspotConfiguration, không chạy trên simulator).
    private func connectWifi(ssid: String, password: String?, security: WifiAuth, hidden: Bool) async {
        let configuration: NEHotspotConfiguration
        if let password, security != .open {
            configuration = NEHotspotConfiguration(ssid: ssid, passphrase: password, isWEP: security == .wep)
        } else {
            configuration = NEHotspotConfiguration(ssid: ssid)
        }
        configuration.hidden = hidden
        do {
            try await NEHotspotConfigurationManager.shared.apply(configuration)
            toast = L("wifi_connected_toast")
        } catch {
            let nsError = error as NSError
            guard nsError.domain == NEHotspotConfigurationErrorDomain else {
                toast = L("wifi_connect_failed_toast")
                return
            }
            switch nsError.code {
            case NEHotspotConfigurationError.alreadyAssociated.rawValue:
                toast = L("wifi_connected_toast")
            case NEHotspotConfigurationError.userDenied.rawValue:
                break // người dùng tự từ chối: không báo lỗi
            default:
                toast = L("wifi_connect_failed_toast")
            }
        }
    }
}
