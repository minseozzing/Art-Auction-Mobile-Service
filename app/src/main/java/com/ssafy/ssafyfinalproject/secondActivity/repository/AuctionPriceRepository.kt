package com.ssafy.ssafyfinalproject.secondActivity.repository

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError

private const val TAG = "AuctionPriceRepository_싸피"
object AuctionPriceRepository {

    private val auctionRef: DatabaseReference =
        FirebaseDatabase
            .getInstance("https://museauction-default-rtdb.firebaseio.com")
//            .getInstance("https://myfirebasechat-457dd-default-rtdb.firebaseio.com")
            .getReference("items")

    // itemId → LiveData<현재가>
    private val priceLiveDataMap =
        mutableMapOf<Int, MutableLiveData<Long>>()

    // itemId → Firebase Listener (중복 방지)
    private val listenerMap =
        mutableMapOf<Int, ValueEventListener>()

    fun observePrice(itemId: Int): LiveData<Long> {
        return priceLiveDataMap.getOrPut(itemId) {
            val liveData = MutableLiveData<Long>()

            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    
                    // 가격에서 Int 범위를 벗어나면 Double로 받아서 Long으로 변환
                    val price =
                        snapshot.child("currentPrice")
                            .getValue(Long::class.java)
                            ?: snapshot.child("currentPrice")
                                .getValue(Double::class.java)
                                ?.toLong()
                            ?: 0L


                    Log.d(
                        TAG,
                        "itemId=$itemId snapshot=${snapshot.value} price=$price"
                    )

                    // ❗ price가 null이면 postValue 하지 않음
                    if (price != 0L) {
                        liveData.postValue(price)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    // 필요 시 로그 처리
                    Log.e(TAG, "Firebase cancelled", error.toException())
                }
            }

            auctionRef.child(itemId.toString())
                .addValueEventListener(listener)

            listenerMap[itemId] = listener
            liveData
        }
    }



    // ViewModel 종료 시 전체 Firebase 리스너 정리
    fun clearAll() {
        listenerMap.forEach { (itemId, listener) ->
            auctionRef.child(itemId.toString())
                .removeEventListener(listener)
        }
        listenerMap.clear()
        priceLiveDataMap.clear()
    }

    fun removeListener(itemId: Int) {
        listenerMap[itemId]?.let { listener ->
            auctionRef.child(itemId.toString())
                .removeEventListener(listener)
        }

        listenerMap.remove(itemId)
        priceLiveDataMap.remove(itemId)
    }
}
