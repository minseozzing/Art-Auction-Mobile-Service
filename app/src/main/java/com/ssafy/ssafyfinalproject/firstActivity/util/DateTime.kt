package com.ssafy.ssafyfinalproject.firstActivity.util


import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateTime {
    fun formatDeadLineLocal(dateTime: String) : String {

        // 'T'는 날짜와 시간을 구분해준다. 'Z'는 전 세계 공통 기준 시간(UTC)를 기준으로 조작 없이(Zero) 출력을 의미
        // '' 치는 이유는 ''를 쳐야 문자로 인식 안 하기 때문
        // (민서야 이렇게 하면 각 나라별로 마감 시간 넣을 수 있데)
        val serverFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
        serverFormat.timeZone = TimeZone.getTimeZone("UTC")

        val date : Date = serverFormat.parse(dateTime)!!

        val localFormat = SimpleDateFormat("yyyy.MM.dd HH:mm:ss", Locale.getDefault())
        localFormat.timeZone = TimeZone.getDefault()

        return localFormat.format(date)
    }
}