package com.ssafy.ssafyfinalproject.secondActivity.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError

object AuctionPriceRepository {

    private val auctionRef: DatabaseReference =
        FirebaseDatabase.getInstance().getReference("auction")

    // itemId → LiveData<현재가>
    private val priceLiveDataMap =
        mutableMapOf<Long, MutableLiveData<Long>>()

    // itemId → Firebase Listener (중복 방지)
    private val listenerMap =
        mutableMapOf<Long, ValueEventListener>()

    fun observePrice(itemId: Long): LiveData<Long> {
        return priceLiveDataMap.getOrPut(itemId) {
            val liveData = MutableLiveData<Long>()

            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val price = snapshot
                        .child("currentPrice")
                        .getValue(Long::class.java) ?: 0L

                    liveData.postValue(price)
                }

                override fun onCancelled(error: DatabaseError) {
                    // 필요 시 로그 처리
                }
            }

            auctionRef.child(itemId.toString())
                .addValueEventListener(listener)

            listenerMap[itemId] = listener
            liveData
        }
    }

    fun removeListener(itemId: Long) {
        listenerMap[itemId]?.let { listener ->
            auctionRef.child(itemId.toString())
                .removeEventListener(listener)
        }

        listenerMap.remove(itemId)
        priceLiveDataMap.remove(itemId)
    }
}
