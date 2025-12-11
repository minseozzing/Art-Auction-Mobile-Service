package com.ssafy.ssafyfinalproject.secondActivity.repository

import com.ssafy.ssafyfinalproject.dto.Cash
import com.ssafy.ssafyfinalproject.dto.MyInfoDto
import com.ssafy.ssafyfinalproject.secondActivity.service.MyInfoService

class MyPageRepository(private val service: MyInfoService) {
    suspend fun getMyInfo(userId: String): MyInfoDto {
        return service.getMyInfo(userId)
    }

    suspend fun updateCash(cash: Cash) : Long
    {
        return service.updateCash(cash);
    }
}
