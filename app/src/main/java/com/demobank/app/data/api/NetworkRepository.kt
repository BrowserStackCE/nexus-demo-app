package com.demobank.app.data.api

import com.demobank.app.data.model.LoginRequest
import com.demobank.app.data.model.LoginResponse
import com.demobank.app.data.model.PostDto
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/**
 * Repository for demo network calls.
 * Responses are optional for UX — traffic generation for BrowserStack is the goal.
 */
class NetworkRepository(
    private val authApi: AuthApi = NetworkModule.authApi,
    private val dashboardApi: DashboardApi = NetworkModule.dashboardApi
) {

    /**
     * POST to ReqRes login. Uses known demo credentials so the call often
     * returns 200; local auth still proceeds regardless of API outcome.
     */
    suspend fun login(email: String, password: String): Result<LoginResponse> = runCatching {
        authApi.login(LoginRequest(email = email, password = password))
    }

    /** GET JSONPlaceholder posts for Dashboard mock transactions. */
    suspend fun fetchPosts(): Result<List<PostDto>> = runCatching {
        dashboardApi.getPosts()
    }

    /**
     * Extra HTTPS calls so Network Logs show more than a single GET.
     * Failures are ignored — the point is visible proxy traffic.
     */
    suspend fun fireShowcaseTraffic(): List<String> = coroutineScope {
        val results = mutableListOf<String>()
        val login = async {
            runCatching { authApi.login(LoginRequest("eve.holt@reqres.in", "cityslicka")) }
                .fold(
                    onSuccess = { "POST reqres.in/api/login → 200" },
                    onFailure = { "POST reqres.in/api/login → ${it.message}" }
                )
        }
        val user = async {
            runCatching { authApi.getUser().string() }
                .fold(
                    onSuccess = { "GET reqres.in/api/users/2 → 200" },
                    onFailure = { "GET reqres.in/api/users/2 → ${it.message}" }
                )
        }
        val posts = async {
            runCatching { dashboardApi.getPosts(limit = 5) }
                .fold(
                    onSuccess = { "GET jsonplaceholder.typicode.com/posts → ${it.size} items" },
                    onFailure = { "GET jsonplaceholder.typicode.com/posts → ${it.message}" }
                )
        }
        val users = async {
            runCatching { dashboardApi.getUsers(limit = 3).string() }
                .fold(
                    onSuccess = { "GET jsonplaceholder.typicode.com/users → 200" },
                    onFailure = { "GET jsonplaceholder.typicode.com/users → ${it.message}" }
                )
        }
        val todo = async {
            runCatching { dashboardApi.getTodo().string() }
                .fold(
                    onSuccess = { "GET jsonplaceholder.typicode.com/todos/1 → 200" },
                    onFailure = { "GET jsonplaceholder.typicode.com/todos/1 → ${it.message}" }
                )
        }
        val create = async {
            runCatching {
                dashboardApi.createPost(
                    mapOf("title" to "nexus-demo", "body" to "network-log", "userId" to "1")
                ).string()
            }.fold(
                onSuccess = { "POST jsonplaceholder.typicode.com/posts → 201" },
                onFailure = { "POST jsonplaceholder.typicode.com/posts → ${it.message}" }
            )
        }
        results += login.await()
        results += user.await()
        results += posts.await()
        results += users.await()
        results += todo.await()
        results += create.await()
        results
    }
}
