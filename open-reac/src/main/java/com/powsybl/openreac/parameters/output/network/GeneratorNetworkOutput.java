/**
 * Copyright (c) 2023, RTE (http://www.rte-france.com)
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 * SPDX-License-Identifier: MPL-2.0
 */
package com.powsybl.openreac.parameters.output.network;

import com.powsybl.ampl.converter.AmplSubset;
import com.powsybl.commons.util.StringToIntMapper;
import com.powsybl.iidm.modification.GeneratorModification;
import com.powsybl.iidm.network.Generator;
import com.powsybl.iidm.network.Network;
import com.powsybl.iidm.network.regulation.RegulationMode;

/**
 * @author Nicolas Pierre {@literal <nicolas.pierre at artelys.com>}
 */
public class GeneratorNetworkOutput extends AbstractNetworkOutput<GeneratorModification> {
    private static final String ELEMENT = "generators";
    public static final int EXPECTED_COLS = 9;
    private static final int ID_COLUMN_INDEX = 1;
    private static final int TARGET_V_COLUMN_INDEX = 4;
    private static final int TARGET_Q_COLUMN_INDEX = 6;

    public GeneratorNetworkOutput(Network network) {
        super(network);
    }

    @Override
    public String getElement() {
        return ELEMENT;
    }

    @Override
    public int getExpectedColumns() {
        return EXPECTED_COLS;
    }

    @Override
    protected void readLine(String[] tokens, StringToIntMapper<AmplSubset> stringToIntMapper) {
        String id = stringToIntMapper.getId(AmplSubset.GENERATOR, Integer.parseInt(tokens[ID_COLUMN_INDEX]));
        Generator generator = network.getGenerator(id);
        double targetV = readDouble(tokens[TARGET_V_COLUMN_INDEX]) * generator.getRegulatingTerminal().getVoltageLevel().getNominalV();
        double targetQ = readDouble(tokens[TARGET_Q_COLUMN_INDEX]);

        GeneratorModification.Modifs modifs = new GeneratorModification.Modifs();
        // The reactive power of a generator in tan(phi) regulation is fixed in the optimization
        if (!generator.isRegulatingWithMode(RegulationMode.REACTIVE_POWER_PER_ACTIVE_POWER)
                && targetQ != generator.getRegulatingTargetQ()) {
            modifs.setTargetQ(targetQ);
        }
        if (targetV != generator.getRegulatingTargetV()) {
            modifs.setTargetV(targetV);
        }
        modifications.add(new GeneratorModification(id, modifs));
    }
}
