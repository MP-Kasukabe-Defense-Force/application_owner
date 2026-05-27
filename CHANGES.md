# 수정사항 정리

## 1. 카카오 주소 검색 + Geocoding 연동

### 배경
가게 등록 시 주소를 텍스트로만 입력받아 위도/경도가 저장되지 않던 문제 해결.

### 추가 파일
| 파일 | 설명 |
|------|------|
| `.env` | 카카오 REST API 키 저장 (gitignore 처리) |
| `data/KakaoGeocoder.kt` | 카카오 주소검색 REST API 호출, 도로명주소 검증, lat/lng 반환 |
| `ui/KakaoAddressWebViewActivity.kt` | Daum 우편번호 WebView, JS Interface로 주소 선택 수신 |
| `res/layout/activity_kakao_address_webview.xml` | WebView 레이아웃 |

### 수정 파일
| 파일 | 변경 내용 |
|------|-----------|
| `.gitignore` | `.env` 추가 |
| `app/build.gradle.kts` | `.env`에서 `KAKAO_REST_API_KEY` 읽어 `BuildConfig`로 주입, `buildConfig = true` 활성화 |
| `res/layout/activity_store_register.xml` | 주소 `EditText` → 읽기전용 `TextView` + "주소 검색" 버튼으로 교체 |
| `ui/StoreRegisterActivity.kt` | 직접 입력 제거, `ActivityResultLauncher`로 WebView 결과(address, lat, lng) 수신 후 저장 |
| `AndroidManifest.xml` | `KakaoAddressWebViewActivity` 등록 |

### 주소 선택 흐름
```
[주소 검색] 버튼
  └─ KakaoAddressWebViewActivity (Daum 우편번호 서비스 WebView)
       └─ 사용자가 주소 선택
            └─ JS Interface → KakaoGeocoder.geocode() → lat/lng 획득
                 └─ setResult(address, lat, lng) → StoreRegisterActivity
                      └─ Supabase store 테이블에 저장
```

### 주의
- `KakaoGeocoder`는 Kakao REST API (`/v2/local/search/address.json`) 사용
- Daum 우편번호 서비스에서 선택된 주소는 항상 유효한 도로명 주소이므로 검증 실패 없음
- DB에는 하이픈 없는 숫자만 저장 (`01012345678`)

---

## 2. 가게 기본정보 수정 기능

### 배경
가게 등록 후 상호명, 카테고리, 주소, 연락처, 영업시간을 수정할 수 없던 문제 해결.

### 추가 파일
| 파일 | 설명 |
|------|------|
| `ui/StoreEditActivity.kt` | 기존 store 데이터 로드 후 수정, `updateStore()` 호출 |

### 수정 파일
| 파일 | 변경 내용 |
|------|-----------|
| `res/layout/activity_store_actions.xml` | 점선 카드(`actionsStoreCard`) id 추가, `clickable`/`focusable` 설정 |
| `ui/StoreActionsActivity.kt` | 점선 카드 클릭 시 `StoreEditActivity` 이동 |
| `AndroidManifest.xml` | `StoreEditActivity` 등록 |

### 진입 경로
```
StoreActionsActivity (가게 정보 등록/메뉴판 등록 화면)
  └─ 맨 위 점선 카드 클릭
       └─ StoreEditActivity
            └─ 기존 데이터 pre-fill (이름, 카테고리, 주소, 연락처, 영업시간)
                 └─ [저장] → OwnerDataStore.updateStore() → Supabase 반영
```

---

## 3. 전화번호 자동 하이픈 포맷

### 추가 파일
| 파일 | 설명 |
|------|------|
| `ui/PhoneTextWatcher.kt` | 입력 중 자동으로 하이픈 삽입 (화면 표시용, DB 저장 시 제거) |

### 포맷 규칙
| 입력 | 표시 |
|------|------|
| `0212345678` | `02-1234-5678` |
| `01012345678` | `010-1234-5678` |
| `0511234567` | `051-123-4567` |
| `05112345678` | `051-1234-5678` |

### 적용 화면
- `StoreRegisterActivity` (가게 등록)
- `StoreEditActivity` (가게 정보 수정)

### 저장 시 처리
`phoneInput.text.toString().filter { it.isDigit() }` 로 하이픈 제거 후 DB 저장.
