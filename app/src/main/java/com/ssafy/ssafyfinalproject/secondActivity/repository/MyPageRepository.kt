package com.ssafy.ssafyfinalproject.secondActivity.repository
import com.ssafy.ssafyfinalproject.dto.Cash
import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.dto.ItemReview
import com.ssafy.ssafyfinalproject.dto.MyInfoDto
import com.ssafy.ssafyfinalproject.secondActivity.service.MyInfoService

class MyPageRepository(private val service: MyInfoService) {
    suspend fun getMyInfo(userId: String): MyInfoDto {
        return service.getMyInfo(userId)
    }
    suspend fun updateAution(itemId: Int,item: Item) = service.autionUpdate(itemId, item)

    suspend fun updateCash(cash: Cash) : Long
    {
        return service.updateCash(cash);
    }

    suspend fun getReviewbyItemAndUser(itemId: Int, userId: String): ItemReview? {
        val res = service.getReviewsByItem(itemId, userId)
        if (res.isSuccessful) {
            val list = res.body() ?: return null
            // 서버가 리스트를 반환하면 첫 번째(있다면) 사용
            return list.firstOrNull()
        }
        return null
    }
    suspend fun createReview(itemId: Int, dto: ItemReview) = service.createReview(itemId, dto)
    suspend fun updateReview(itemId: Int, dto: ItemReview) = service.updateReview(itemId, dto)
    suspend fun deleteReview(itemId: Int, userId: String) = service.deleteReview(itemId, userId)


}
