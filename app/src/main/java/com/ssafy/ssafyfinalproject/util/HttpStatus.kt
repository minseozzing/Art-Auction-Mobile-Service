package com.ssafy.ssafyfinalproject.util

object HttpStatus {
    // 2xx: 성공
    const val OK = 200                     // 일반 성공
    const val CREATED = 201                // 리소스 생성 (ex. 회원가입)
    const val NO_CONTENT = 204             // 응답 바디 없음 (ex. 삭제 성공)

    // 4xx: 클라이언트 오류
    const val BAD_REQUEST = 400            // 잘못된 요청 (필수 값 누락 등)
    const val UNPROCESSABLE_ENTITY = 422   // ?? ?? ??? (ex. ??? ??)
    const val UNAUTHORIZED = 401           // 인증 필요 (ex. 로그인 필요)
    const val FORBIDDEN = 403              // 권한 없음
    const val NOT_FOUND = 404              // 리소스 없음 (잘못된 URL 등)
    const val CONFLICT = 409               // 중복 충돌 (ex. 아이디 중복)

    // 5xx: 서버 오류
    const val INTERNAL_SERVER_ERROR = 500  // 서버 내부 오류
    const val BAD_GATEWAY = 502            // 게이트웨이 오류
    const val SERVICE_UNAVAILABLE = 503    // 서비스 일시 중단

    // 앱 내부에서만 사용하는 코드
    const val NETWORK_ERROR = -1           // 네트워크 연결 실패 등
                                           // 500 코드 때면 이거 사용
}
