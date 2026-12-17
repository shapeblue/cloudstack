//
// Licensed to the Apache Software Foundation (ASF) under one
// or more contributor license agreements.  See the NOTICE file
// distributed with this work for additional information
// regarding copyright ownership.  The ASF licenses this file
// to you under the Apache License, Version 2.0 (the
// "License"); you may not use this file except in compliance
// with the License.  You may obtain a copy of the License at
//
//   http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing,
// software distributed under the License is distributed on an
// "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
// KIND, either express or implied.  See the License for the
// specific language governing permissions and limitations
// under the License.
//

package org.apache.cloudstack.utils.identity;

import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.net.NetworkInterface;

import org.apache.commons.lang3.StringUtils;

import com.cloud.utils.PropertiesUtil;
import com.cloud.utils.component.AdapterBase;
import com.cloud.utils.component.ComponentLifecycle;
import com.cloud.utils.component.SystemIntegrityChecker;
import com.cloud.utils.exception.CloudRuntimeException;
import com.cloud.utils.net.MacAddress;

public class ManagementServerNode extends AdapterBase implements SystemIntegrityChecker {

    private static final long s_nodeId = getNodeId();

    /**
     * Uses the MAC of the interface holding cluster.node.IP, so the id does not change when the OS lists
     * the interfaces in a different order. Falls back to the first MAC found when that interface has no
     * MAC (e.g. cluster.node.IP=127.0.0.1 on a single management server).
     */
    private static long getNodeId() {
        Long id = getMacOfInterfaceWithIp(getClusterNodeIp());
        return id != null ? id : MacAddress.getMacAddress().toLong();
    }

    private static String getClusterNodeIp() {
        try {
            File file = PropertiesUtil.findConfigFile("db.properties");
            return file == null ? null : PropertiesUtil.loadFromFile(file).getProperty("cluster.node.IP");
        } catch (IOException e) {
            return null;
        }
    }

    static Long getMacOfInterfaceWithIp(String ip) {
        if (StringUtils.isBlank(ip)) {
            return null;
        }
        try {
            NetworkInterface nic = NetworkInterface.getByInetAddress(InetAddress.getByName(ip.trim()));
            return nic == null ? null : macToId(nic.getHardwareAddress());
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Same encoding as {@link MacAddress#toLong()}, so the id stays the same where the old logic already
     * picked this interface.
     */
    static Long macToId(byte[] mac) {
        if (mac == null || mac.length != 6) {
            return null;
        }
        long id = 0;
        for (byte b : mac) {
            id = (id << 8) | (b & 0xff);
        }
        return id > 0 ? id : null;
    }

    public ManagementServerNode() {
        setRunLevel(ComponentLifecycle.RUN_LEVEL_FRAMEWORK_BOOTSTRAP);
    }

    @Override
    public void check() {
        if (s_nodeId <= 0) {
            throw new CloudRuntimeException("Unable to get the management server node id");
        }
    }

    public static long getManagementServerId() {
        return s_nodeId;
    }

    @Override
    public boolean start() {
        try {
            check();
        } catch (Exception e) {
            logger.error("System integrity check exception", e);
            System.exit(1);
        }
        return true;
    }
}
