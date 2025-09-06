        package com.pradip.dummyapp.di

        import android.content.Context
        import okhttp3.Interceptor
        import okhttp3.MediaType.Companion.toMediaTypeOrNull
        import okhttp3.Protocol
        import okhttp3.Response
        import okhttp3.ResponseBody.Companion.toResponseBody
        import java.io.IOException
        import javax.inject.Inject

        class MockInterceptor @Inject constructor(private val context: Context) : Interceptor {

            override fun intercept(chain: Interceptor.Chain): Response {
                val request = chain.request()
                val url = request.url.toString()

                // Check if the request is for our mock endpoint
                if (url.endsWith("mock/sample")) {
                    try {
                        val jsonString = context.assets.open("sample.json")
                            .bufferedReader()
                            .use { it.readText() }

                        return Response.Builder()
                            .code(200)
                            .message(jsonString)
                            .request(request)
                            .protocol(Protocol.HTTP_1_1)
                            .body(jsonString.toResponseBody("application/json".toMediaTypeOrNull()))
                            .addHeader("content-type", "application/json")
                            .build()
                    } catch (e: IOException) {
                        e.printStackTrace()
                        // Return an error response if reading the file fails
                        return Response.Builder()
                            .code(500)
                            .message("Error reading mock data")
                            .request(request)
                            .protocol(Protocol.HTTP_1_1)
                            .body("{}".toResponseBody("application/json".toMediaTypeOrNull()))
                            .build()
                    }
                }
                // For other requests, proceed as normal
                return chain.proceed(request)
            }
        }
        