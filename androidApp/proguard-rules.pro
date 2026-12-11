# R8 bật cho bản release. ML Kit, CameraX, Room, Koin, Compose đã kèm sẵn consumer rules.
# Giữ thông tin dòng để đọc stack trace; nếu gặp lỗi chỉ xuất hiện ở bản release thì bổ sung quy tắc ở đây kèm lý do.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Voyager lưu Screen/Tab bằng Java Serialization khi tiến trình bị hệ thống thu hồi: không được đổi tên/xoá thành viên.
-keepclassmembers class * implements java.io.Serializable {
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}
-keep class com.damminhchien.qrscan.**.*Screen { *; }
