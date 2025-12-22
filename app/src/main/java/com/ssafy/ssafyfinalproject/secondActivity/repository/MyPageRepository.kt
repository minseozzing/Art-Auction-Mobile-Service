package com.ssafy.ssafyfinalproject.secondActivity.repository
import android.util.Log
import com.ssafy.ssafyfinalproject.dto.Cash
import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.dto.ItemReview
import com.ssafy.ssafyfinalproject.dto.MyInfoDto
import com.ssafy.ssafyfinalproject.secondActivity.service.MyInfoService
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response
private const val TAG = "MyPageRepository_싸피"
class MyPageRepository(private val service: MyInfoService) {
    suspend fun getMyInfo(userId: String): MyInfoDto {
        return service.getMyInfo(userId)
    }
    suspend fun updateAution(itemId: Int,item: Item) = service.autionUpdate(itemId, item)

    suspend fun updateCash(cash: Cash) : Long
    {
        return service.updateCash(cash);
    }

    suspend fun postUserProfile(userId : String, imagePart: MultipartBody.Part) : Response<Void> {
        Log.d(TAG, "postUserProfile: 서비스 동작 유무 확인")
        val userIdBody = userId.toRequestBody("text/plain".toMediaType())
        return service.postUserProfile(userIdBody, imagePart)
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

    suspend fun confirmReceive(itemId: Int, userId: String) = service.confirmReceive(itemId, userId)

}
