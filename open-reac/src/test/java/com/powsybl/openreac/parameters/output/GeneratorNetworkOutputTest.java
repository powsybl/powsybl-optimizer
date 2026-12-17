/**
 * Copyright (c) 2026, RTE (http://www.rte-france.com)
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 * SPDX-License-Identifier: MPL-2.0
 */
package com.powsybl.openreac.parameters.output;

import com.powsybl.ampl.converter.AmplSubset;
import com.powsybl.commons.util.StringToIntMapper;
import com.powsybl.iidm.modification.GeneratorModification;
import com.powsybl.iidm.network.Network;
import com.powsybl.iidm.network.regulation.RegulationMode;
import com.powsybl.openreac.network.VoltageControlNetworkFactory;
import com.powsybl.openreac.parameters.output.network.GeneratorNetworkOutput;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * @author Oscar Lamolet {@literal <lamoletoscar at proton.me>}
 */
class GeneratorNetworkOutputTest {

    @Test
    void readTanPhiRegulation() throws IOException {
        Network network = VoltageControlNetworkFactory.createWithGeneratorRemoteControl();
        // tan(phi) * targetP = 33.33 MVar, written 33.3 by AMPL
        network.getGenerator("g2").newVoltageRegulation()
                .withMode(RegulationMode.REACTIVE_POWER_PER_ACTIVE_POWER)
                .withSlope(0.3333)
                .withRegulating(true)
                .build();
        GeneratorNetworkOutput output = new GeneratorNetworkOutput(network);
        StringToIntMapper<AmplSubset> mapper = new StringToIntMapper<>(AmplSubset.class);
        mapper.newInt(AmplSubset.GENERATOR, "g1");
        mapper.newInt(AmplSubset.GENERATOR, "g2");
        try (InputStream input = getClass().getResourceAsStream("/mock_outputs/reactiveopf_results_generators_tanphi.csv");
             InputStreamReader in = new InputStreamReader(input);
             BufferedReader reader = new BufferedReader(in)) {
            output.read(reader, mapper);
            List<GeneratorModification> modifications = output.getModifications();
            assertEquals(2, modifications.size());
            assertEquals("g1", modifications.get(0).getGeneratorId());
            assertEquals(30.2, modifications.get(0).getModifs().getTargetQ());
            // the target Q of a generator in tan(phi) regulation is never written back
            assertEquals("g2", modifications.get(1).getGeneratorId());
            assertNull(modifications.get(1).getModifs().getTargetQ());
        }
    }
}
