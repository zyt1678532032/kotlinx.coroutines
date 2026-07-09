package kotlinx.coroutines

import kotlinx.coroutines.testing.*
import kotlin.coroutines.CoroutineContext
import kotlin.test.*

class NonCancellableTest : TestBase() {

    @Test
    fun test_NoCancellable_withContext() {
        runTest {
            assertEquals(NonCancellable[Job], NonCancellable)
            launch {
                // 简单来说withContext会创建一个新的Job, 但是这个新的Job不会和NonCancellable产生parent和children的联系，
                // 是一个独立的Job，所以当parent取消时，这个Job还是会正常运行
                withContext(NonCancellable) {
                    expect(2)
                    val parentJob = coroutineContext[Job]?.parent
                    // 这里为null的原因是NonCancellable的attachChild这个方法返回的是NonDisposableHandle，parent一直为null
                    assertNull(parentJob)
                }
            }
            expect(1)
            yield()
            finish(3)
        }
    }

    @Test
    fun test_NoCancellable_with_launch() {
        runTest {
            var job: Job? = null
            val parentJob = launch {
                expect(2)
                job = launch(NonCancellable as CoroutineContext) {
                    expect(4)
                    launch {
                        expect(5)
                    }
                }
            }
            expect(1)
            yield()
            expect(3)
            yield()
            assertNotNull(job)
            assertNull(job.parent)
            parentJob.cancel()
            assertFalse(job.isCancelled)
            yield()
            finish(6)
        }
    }

    @Test
    fun testNonCancellable() = runTest {
        expect(1)
        val job = async {
            withContext(NonCancellable) {
                expect(2)
                yield()
                expect(4)
            }

            expect(5)
            yield()
            expectUnreached()
        }

        yield()
        job.cancel()
        expect(3)
        assertTrue(job.isCancelled)
        try {
            job.await()
            expectUnreached()
        } catch (e: JobCancellationException) {
            if (RECOVER_STACK_TRACES) {
                val cause = e.cause as JobCancellationException // shall be recovered JCE
                assertNull(cause.cause)
            } else {
                assertNull(e.cause)
            }
            finish(6)
        }
    }

    @Test
    fun testNonCancellableWithException() = runTest {
        expect(1)
        val deferred = async(NonCancellable) {
            withContext(NonCancellable) {
                expect(2)
                yield()
                expect(4)
            }

            expect(5)
            yield()
            expectUnreached()
        }

        yield()
        deferred.cancel(TestCancellationException("TEST"))
        expect(3)
        assertTrue(deferred.isCancelled)
        try {
            deferred.await()
            expectUnreached()
        } catch (e: TestCancellationException) {
            assertEquals("TEST", e.message)
            finish(6)
        }
    }

    @Test
    fun testNonCancellableFinally() = runTest {
        expect(1)
        val job = async {
            try {
                expect(2)
                yield()
                expectUnreached()
            } finally {
                withContext(NonCancellable) {
                    expect(4)
                    yield()
                    expect(5)
                }
            }

            expectUnreached()
        }

        yield()
        job.cancel()
        expect(3)
        assertTrue(job.isCancelled)

        try {
            job.await()
            expectUnreached()
        } catch (e: CancellationException) {
            finish(6)
        }
    }

    @Test
    fun testNonCancellableTwice() = runTest {
        expect(1)
        val job = async {
            withContext(NonCancellable) {
                expect(2)
                yield()
                expect(4)
            }

            withContext(NonCancellable) {
                expect(5)
                yield()
                expect(6)
            }
        }

        yield()
        job.cancel()
        expect(3)
        assertTrue(job.isCancelled)
        try {
            job.await()
            expectUnreached()
        } catch (e: JobCancellationException) {
            if (RECOVER_STACK_TRACES) {
                val cause = e.cause as JobCancellationException // shall be recovered JCE
                assertNull(cause.cause)
            } else {
                assertNull(e.cause)
            }
            finish(7)
        }
    }
}
