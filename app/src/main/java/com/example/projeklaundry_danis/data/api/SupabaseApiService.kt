package com.example.projeklaundry_danis.data.api

import com.example.projeklaundry_danis.data.model.OrderModel
import com.example.projeklaundry_danis.data.model.ServiceModel
import com.example.projeklaundry_danis.data.model.UserModel
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseApiService {
    @GET("users")
    suspend fun loginUser(
        @Query("or") accountFilter: String,
        @Query("password") passwordFilter: String
    ): Response<List<UserModel>>

    @POST("users")
    @Headers("Prefer: return=representation")
    suspend fun registerUser(@Body user: UserModel): Response<List<UserModel>>

    @GET("services")
    suspend fun getServices(): Response<List<ServiceModel>>

    @POST("services")
    @Headers("Prefer: return=representation")
    suspend fun createService(@Body service: ServiceModel): Response<List<ServiceModel>>

    @PATCH("services")
    @Headers("Prefer: return=representation")
    suspend fun updateService(
        @Query("id") idFilter: String,
        @Body service: ServiceModel
    ): Response<List<ServiceModel>>

    @DELETE("services")
    suspend fun deleteService(@Query("id") idFilter: String): Response<Unit>

    @GET("orders")
    suspend fun getOrders(): Response<List<OrderModel>>

    @GET("orders")
    suspend fun getOrder(@Query("id") idFilter: String): Response<List<OrderModel>>

    @POST("orders")
    @Headers("Prefer: return=representation")
    suspend fun createOrder(@Body order: OrderModel): Response<List<OrderModel>>

    @PATCH("orders")
    @Headers("Prefer: return=representation")
    suspend fun updateOrder(
        @Query("id") idFilter: String,
        @Body order: OrderModel
    ): Response<List<OrderModel>>

    @DELETE("orders")
    suspend fun deleteOrder(@Query("id") idFilter: String): Response<Unit>
}
