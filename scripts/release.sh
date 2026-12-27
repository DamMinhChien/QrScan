#!/usr/bin/env bash
# Phát hành QrScan: kiểm tra điều kiện, nâng phiên bản, chạy detekt + test + build, commit,
# đẩy dev, fast-forward main, đánh tag vX.Y.Z và đẩy tag (tag kích hoạt workflow release.yml).
#
# Dùng:  bash scripts/release.sh <X.Y.Z> [--dry-run] [--co-author "Tên model"]
#
# Trước khi chạy, ghi chú "Có gì mới" của bản này phải được viết sẵn (chưa commit hoặc đã commit) ở:
#   androidApp/src/main/res/values/whats_new.xml
#   androidApp/src/main/res/values-en/whats_new.xml
#   androidApp/src/main/kotlin/com/damminhchien/qrscan/whatsnew/WhatsNewCatalog.kt
# release.yml lấy các chuỗi đó làm ghi chú phát hành. Script chỉ nâng android-versionName/versionCode
# trong gradle/libs.versions.toml và MARKETING_VERSION trong iosApp/project.yml, không viết ghi chú.
# Cần bash và GNU sed/sort (Git Bash trên Windows hoặc Linux).
set -euo pipefail
cd "$(dirname "$0")/.."

die() { echo "LỖI: $*" >&2; exit 1; }
say() { echo "==> $*"; }

VERSION=""
DRY_RUN=0
CO_AUTHOR=""
while [ $# -gt 0 ]; do
  case "$1" in
    --dry-run) DRY_RUN=1 ;;
    --co-author) shift; CO_AUTHOR="${1:-}" ;;
    -*) die "Tham số lạ: $1" ;;
    *) [ -z "$VERSION" ] || die "Chỉ nhận một phiên bản"; VERSION="$1" ;;
  esac
  shift
done
[[ "$VERSION" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || die "Cần phiên bản dạng X.Y.Z, ví dụ: bash scripts/release.sh 1.0.6"

TAG="v$VERSION"
TOML="gradle/libs.versions.toml"
RES="androidApp/src/main/res"
CATALOG="androidApp/src/main/kotlin/com/damminhchien/qrscan/whatsnew/WhatsNewCatalog.kt"
IOS_YML="iosApp/project.yml"
ALLOWED=("$TOML" "$RES/values/whats_new.xml" "$RES/values-en/whats_new.xml" "$CATALOG" "$IOS_YML")
KEY="whats_new_${VERSION//./_}_1"

CUR_NAME=$(sed -nE 's/^android-versionName = "([^"]*)".*/\1/p' "$TOML")
CUR_CODE=$(sed -nE 's/^android-versionCode = "([^"]*)".*/\1/p' "$TOML")
[ -n "$CUR_NAME" ] && [ -n "$CUR_CODE" ] || die "Không đọc được phiên bản hiện tại trong $TOML"

say "Kiểm tra điều kiện"
[ "$(git branch --show-current)" = "dev" ] || die "Phải đang ở nhánh dev (hiện tại: $(git branch --show-current))"
git fetch -q origin
# Bản đầu tiên (chưa có tag v* nào) được phát hành đúng số đang có trong libs.versions.toml.
FIRST=0
if [ "$CUR_NAME" = "$VERSION" ] && [ -z "$(git ls-remote --tags origin 'refs/tags/v*')" ]; then
  FIRST=1
else
  [ "$(printf '%s\n%s\n' "$CUR_NAME" "$VERSION" | sort -V | tail -n1)" = "$VERSION" ] && [ "$CUR_NAME" != "$VERSION" ] \
    || die "Phiên bản $VERSION phải lớn hơn bản hiện tại $CUR_NAME"
fi
git rev-parse -q --verify "refs/tags/$TAG" >/dev/null && die "Tag $TAG đã có ở máy này"
[ -z "$(git ls-remote --tags origin "refs/tags/$TAG")" ] || die "Tag $TAG đã có trên GitHub"
[ "$(git rev-list --count dev..origin/dev)" = "0" ] || die "dev ở máy đang thiếu commit của origin/dev, chạy git pull --rebase trước"
HAS_MAIN=0
git rev-parse -q --verify refs/remotes/origin/main >/dev/null && HAS_MAIN=1
if [ "$HAS_MAIN" = 1 ]; then
  git merge-base --is-ancestor origin/main dev || die "main có commit mà dev chưa có, không fast-forward được. Merge main về dev trước"
fi

CHANGED=$(git diff --name-only HEAD)
for f in $CHANGED; do
  ok=0
  for a in "${ALLOWED[@]}"; do [ "$f" = "$a" ] && ok=1; done
  [ "$ok" = 1 ] || die "Có thay đổi chưa commit ngoài danh sách ghi chú phát hành: $f. Commit hoặc bỏ nó trước"
done

for dir in values values-en; do
  grep -qs "name=\"$KEY\"" "$RES/$dir/whats_new.xml" || die "Thiếu chuỗi $KEY trong $dir/whats_new.xml"
done
grep -q "\"$VERSION\" to listOf" "$CATALOG" || die "Thiếu mục \"$VERSION\" trong WhatsNewCatalog.kt"
grep -q "import com.damminhchien.qrscan.R" "$CATALOG" || die "Thiếu import com.damminhchien.qrscan.R trong WhatsNewCatalog.kt"
grep -q "R\.string\.$KEY" "$CATALOG" || die "Thiếu R.string.$KEY trong WhatsNewCatalog.kt"

NEW_CODE=$((CUR_CODE + 1))
[ "$FIRST" = 0 ] || NEW_CODE=$CUR_CODE
say "Sẵn sàng: $CUR_NAME (code $CUR_CODE) -> $VERSION (code $NEW_CODE), tag $TAG"
if [ "$DRY_RUN" = 1 ]; then say "Chạy thử (--dry-run): dừng ở đây, chưa sửa hay đẩy gì."; exit 0; fi

trap 'git checkout -q dev 2>/dev/null || true' EXIT

say "Nâng phiên bản trong $TOML"
sed -i -E "s/^(android-versionName = \")[^\"]*(\")/\1$VERSION\2/; s/^(android-versionCode = \")[^\"]*(\")/\1$NEW_CODE\2/" "$TOML"
  # iOS dùng cùng số phiên bản, nếu không bản iOS sẽ luôn báo "có bản mới".
  sed -i -E "s/^([[:space:]]*MARKETING_VERSION: \")[^\"]*(\")/\1$VERSION\2/" "$IOS_YML"

say "Chạy detekt, test, build debug (giống release.yml)"
./gradlew detekt :core:testAndroidHostTest :androidApp:testDebugUnitTest :androidApp:assembleDebug

if [ "$FIRST" = 0 ]; then
  say "Commit"
  MSG=$(mktemp)
  {
    echo "chore: nâng phiên bản lên $VERSION và thêm ghi chú Có gì mới"
    if [ -n "$CO_AUTHOR" ]; then echo; echo "Co-Authored-By: $CO_AUTHOR <noreply@anthropic.com>"; fi
  } > "$MSG"
  git add -- "${ALLOWED[@]}"
  git commit -q -F "$MSG"
  rm -f "$MSG"
fi

say "Đẩy dev, fast-forward main, đánh tag $TAG"
git push origin dev
if [ "$HAS_MAIN" = 1 ]; then
  git checkout -q main
  git merge --ff-only origin/main
  git merge --ff-only dev
else
  say "Chưa có nhánh main: tạo từ dev"
  git checkout -q -B main dev
fi
git push origin main
git tag -a "$TAG" -m "$TAG"
git push origin "$TAG"
git checkout -q dev

say "Xong. dev và main cùng ở $(git rev-parse --short HEAD), tag $TAG đã đẩy."
say "Workflow Release đang chạy: https://github.com/DamMinhChien/QrScan/actions/workflows/release.yml"
