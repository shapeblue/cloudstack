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

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Collections;

import org.junit.Assert;
import org.junit.Assume;
import org.junit.Test;

public class ManagementServerNodeTest {

    @Test
    public void macToIdUsesTheSameEncodingAsMacAddress() {
        byte[] mac = {0x00, 0x50, 0x56, (byte) 0x9a, 0x0b, (byte) 0xff};
        Assert.assertEquals(Long.valueOf(Long.parseLong("0050569A0BFF", 16)), ManagementServerNode.macToId(mac));
    }

    @Test
    public void macToIdRejectsMissingOrUnusableMacs() {
        Assert.assertNull(ManagementServerNode.macToId(null));
        Assert.assertNull(ManagementServerNode.macToId(new byte[6]));
        Assert.assertNull(ManagementServerNode.macToId(new byte[20]));
    }

    @Test
    public void getMacOfInterfaceWithIpReturnsNullWithoutAUsableInterface() {
        Assert.assertNull(ManagementServerNode.getMacOfInterfaceWithIp(null));
        Assert.assertNull(ManagementServerNode.getMacOfInterfaceWithIp(" "));
        Assert.assertNull(ManagementServerNode.getMacOfInterfaceWithIp("127.0.0.1"));
        Assert.assertNull(ManagementServerNode.getMacOfInterfaceWithIp("192.0.2.1"));
    }

    @Test
    public void getMacOfInterfaceWithIpUsesTheInterfaceHoldingTheIp() throws SocketException {
        for (NetworkInterface nic : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            Long expected = ManagementServerNode.macToId(nic.getHardwareAddress());
            if (expected == null) {
                continue;
            }
            for (InetAddress address : Collections.list(nic.getInetAddresses())) {
                if (address instanceof Inet4Address) {
                    Assert.assertEquals(expected, ManagementServerNode.getMacOfInterfaceWithIp(address.getHostAddress()));
                    return;
                }
            }
        }
        Assume.assumeTrue("No interface with a MAC and an IPv4 address", false);
    }

    @Test
    public void isNonLoopbackAddressIsTrueOnlyForRealAddresses() {
        Assert.assertFalse(ManagementServerNode.isNonLoopbackAddress(null));
        Assert.assertFalse(ManagementServerNode.isNonLoopbackAddress(" "));
        Assert.assertFalse(ManagementServerNode.isNonLoopbackAddress("127.0.0.1"));
        Assert.assertTrue(ManagementServerNode.isNonLoopbackAddress("192.0.2.1"));
        Assert.assertTrue(ManagementServerNode.isNonLoopbackAddress(" 192.0.2.1 "));
    }
}
