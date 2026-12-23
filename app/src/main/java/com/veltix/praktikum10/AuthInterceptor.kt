    package com.veltix.praktikum10

    import okhttp3.Interceptor
    import okhttp3.Response

    class AuthInterceptor(
        private val session: SessionManager
    ) : Interceptor {

        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
            val token = session.token()

            if (token.isNullOrBlank()) {
                return chain.proceed(request)
            }

            val requestWithToken = request.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()

            return chain.proceed(requestWithToken)
        }
    }