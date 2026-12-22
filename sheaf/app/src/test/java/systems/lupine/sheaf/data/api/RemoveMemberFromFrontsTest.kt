package systems.lupine.sheaf.data.api

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import systems.lupine.sheaf.data.model.FrontRead
import systems.lupine.sheaf.data.model.FrontReplace
import systems.lupine.sheaf.data.model.FrontUpdate
import kotlin.test.Test

class RemoveMemberFromFrontsTest {

    private val t = "2026-08-01T12:00:00Z"

    private fun front(id: String, vararg members: String) = FrontRead(
        id = id,
        systemId = "s1",
        memberIds = members.toList(),
        startedAt = "2026-08-01T00:00:00Z",
        endedAt = null,
    )

    private val api = mockk<SheafApiService> {
        coEvery { replaceFront(any(), any()) } returns front("new", "a")
        coEvery { updateFront(any(), any()) } returns front("old", "a")
    }

    @Test fun `ends the co-front when the rest already have their own front`() = runTest {
        val fronts = listOf(front("f1", "a"), front("f2", "a", "b"))

        api.removeMemberFromFronts(fronts, "b", t)

        coVerify(exactly = 1) { api.updateFront("f2", FrontUpdate(endedAt = t)) }
        confirmVerified(api)
    }

    @Test fun `spots the clash whatever order the members are in`() = runTest {
        val fronts = listOf(front("f1", "a", "c"), front("f2", "c", "b", "a"))

        api.removeMemberFromFronts(fronts, "b", t)

        coVerify(exactly = 1) { api.updateFront("f2", FrontUpdate(endedAt = t)) }
        confirmVerified(api)
    }

    @Test fun `removing the shared member ends the solo front and shrinks the other`() = runTest {
        val fronts = listOf(front("f1", "a"), front("f2", "a", "b"))

        api.removeMemberFromFronts(fronts, "a", t)

        coVerify(exactly = 1) { api.updateFront("f1", FrontUpdate(endedAt = t)) }
        coVerify(exactly = 1) { api.replaceFront("f2", FrontReplace(memberIds = listOf("b"), startedAt = t)) }
        confirmVerified(api)
    }

    @Test fun `still replaces when only some of the rest front elsewhere`() = runTest {
        val fronts = listOf(front("f1", "a"), front("f2", "a", "b", "c"))

        api.removeMemberFromFronts(fronts, "b", t)

        coVerify(exactly = 1) {
            api.replaceFront("f2", FrontReplace(memberIds = listOf("a", "c"), startedAt = t))
        }
        confirmVerified(api)
    }
}
