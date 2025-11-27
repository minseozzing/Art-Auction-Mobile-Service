package com.ssafy.ssafyfinalproject.util

object HttpStatus {
    const val OK = 200                     // 일반 성공
    const val CREATED = 201                // 리소스 생성 (ex. 회원가입)
    const val NO_CONTENT = 204             // 응답 바디 없음 (DELETE 등)

    const val BAD_REQUEST = 400            // 요청 오류 (필수 값 누락 등)
    const val UNAUTHORIZED = 401           // 인증 필요 (ex. 토큰 없음)
    const val FORBIDDEN = 403              // 권한 없음
    const val NOT_FOUND = 404              // 리소스 없음
    const val CONFLICT = 409               // 중복 충돌 (ex. 아이디 중복)

    const val NETWORK_ERROR = -1           // 네트워크 연결 실패, 예외 발생 등
                                           // 서버가 죽을 경우 NETWORK_ERROR로 처리하자 민서야
}