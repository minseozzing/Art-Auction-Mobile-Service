package com.ssafy.ssafyfinalproject.util

import com.ssafy.ssafyfinalproject.ApplicationClass
import java.util.concurrent.ConcurrentHashMap

object ApiProvider {
    @PublishedApi
    internal val cache = ConcurrentHashMap<Class<*>, Any>()

    @Suppress("UNCHECKED_CAST")
    inline fun <reified T> service(): T {
        return cache.getOrPut(T::class.java) {
            ApplicationClass.retrofit.create(T::class.java)
        } as T
    }
}
