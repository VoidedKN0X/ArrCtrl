package com.vknxworks.arrctrl.data.server

import com.vknxworks.arrctrl.data.net.TestResult
import com.vknxworks.arrctrl.data.server.ServerStatus.Check
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ServerStatusTest {
    /** Only a server that gave no answer is asked again: not one that is fine, not a refused key, not one being checked. */
    @Test fun whatIsCheckedAgain() {
        for (r in listOf(TestResult.Unreachable("made up"), TestResult.HostNotFound, TestResult.Refused, TestResult.Timeout)) assertTrue("$r", noAnswer(Check.Done(r)))
        for (r in listOf(TestResult.Ok("1"), TestResult.BadKey, TestResult.BadLogin, TestResult.Banned, TestResult.LoginLost, TestResult.HttpError(500))) assertFalse("$r", noAnswer(Check.Done(r)))
        assertFalse(noAnswer(Check.Checking))
        assertFalse(noAnswer(null))
    }
}
