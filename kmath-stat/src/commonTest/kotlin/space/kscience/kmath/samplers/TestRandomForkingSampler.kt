/*
 * Copyright 2018-2026 KMath contributors.
 * Use of this source code is governed by the Apache 2.0 license that can be found in the license/LICENSE.txt file.
 */

package space.kscience.kmath.samplers

import kotlinx.coroutines.test.runTest
import space.kscience.kmath.UnstableKMathAPI
import space.kscience.kmath.operations.Float64Field
import space.kscience.kmath.random.RandomGenerator
import kotlin.math.exp
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(UnstableKMathAPI::class)
class TestRandomForkingSampler {

    @Test
    fun wideForkTest() = runTest {
        val width = 64
        val depth = 10
        val chain = RandomForkingSampler.metropolisHastings(
            scope = backgroundScope,
            algebra = Float64Field,
            startPoint = { 0.0 },
            stepSampler = GaussianSampler(0.0, 0.5),
            initialEnergy = 1.0,
            energySplitRule = {
                when {
                    generation == 0 -> List(width) { energy }
                    generation < depth -> listOf(energy)
                    else -> emptyList()
                }
            },
            targetPdf = { exp(-it * it / 2) },
        ).sample(RandomGenerator.default(1))

        var count = 0
        while (chain.next() != null) count++
        assertEquals(1 + width * depth, count)
    }
}
