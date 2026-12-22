// 닉네임 규칙: 앞뒤 공백 제외 2~12자, 중복 허용 (백엔드 UserNicknameRequest와 같아야 합니다)
export const NICKNAME_MAX = 12

// 문제가 있으면 안내 문구를, 없으면 빈 문자열을 돌려줍니다.
export const nicknameError = (value) =>
  value.length < 2 || value.length > NICKNAME_MAX ? '닉네임은 2~12자로 입력해 주세요.' : ''
