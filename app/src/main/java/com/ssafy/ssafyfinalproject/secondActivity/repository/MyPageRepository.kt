package com.ssafy.ssafyfinalproject.secondActivity.repository
import android.util.Log
import com.ssafy.ssafyfinalproject.dto.Cash
import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.dto.ItemReview
import com.ssafy.ssafyfinalproject.dto.MyInfoDto
import com.ssafy.ssafyfinalproject.secondActivity.service.MyInfoService
import com.ssafy.ssafyfinalproject.util.ApiCall
import com.ssafy.ssafyfinalproject.util.ApiProvider
import com.ssafy.ssafyfinalproject.util.ApiResult
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
private const val TAG = "MyPageRepository_싸피"
class MyPageRepository {
    private val service: MyInfoService = ApiProvider.service()
    suspend fun getMyInfo(userId: String): ApiResult<MyInfoDto> =
        ApiCall.safeCall { service.getMyInfo(userId) }

    suspend fun updateAuction(itemId: Int, item: Item): ApiResult<Unit> =
        ApiCall.safeResponseCall { service.updateAuction(itemId, item) }

    suspend fun updateCash(cash: Cash): ApiResult<Long> =
        ApiCall.safeCall { service.updateCash(cash) }

    suspend fun postUserProfile(userId: String, imagePart: MultipartBody.Part): ApiResult<Unit> {
        Log.d(TAG, "postUserProfile: 서비스 동작 유무 확인")
        val userIdBody = userId.toRequestBody("text/plain".toMediaType())
        return ApiCall.safeResponseCall { service.postUserProfile(userIdBody, imagePart) }
    }

    suspend fun getReviewbyItemAndUser(
        itemId: Int,
        userId: String
    ): ApiResult<ItemReview?> {
        return when (val res = ApiCall.safeResponseCall { service.getReviewsByItem(itemId, userId) }) {
            is ApiResult.Success -> ApiResult.Success(res.data.firstOrNull(), res.code)
            is ApiResult.Error -> res
        }
    }

    suspend fun createReview(itemId: Int, dto: ItemReview): ApiResult<ItemReview> =
        ApiCall.safeResponseCall { service.createReview(itemId, dto) }

    suspend fun updateReview(itemId: Int, dto: ItemReview): ApiResult<Unit> =
        ApiCall.safeResponseCall { service.updateReview(itemId, dto) }

    suspend fun deleteReview(itemId: Int, userId: String): ApiResult<Unit> =
        ApiCall.safeResponseCall { service.deleteReview(itemId, userId) }

    suspend fun confirmReceive(itemId: Int, userId: String): ApiResult<Unit> =
        ApiCall.safeResponseCall { service.confirmReceive(itemId, userId) }

}
