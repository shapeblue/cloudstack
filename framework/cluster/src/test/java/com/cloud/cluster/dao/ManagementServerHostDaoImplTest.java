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

package com.cloud.cluster.dao;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.cloudstack.management.ManagementServerHost.State;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import com.cloud.cluster.ManagementServerHostVO;

@RunWith(MockitoJUnitRunner.class)
public class ManagementServerHostDaoImplTest {

    @Spy
    ManagementServerHostDaoImpl dao = new ManagementServerHostDaoImpl();

    private void mockIps(List<String> nonUp, String... up) {
        Mockito.doReturn(new ArrayList<>(nonUp)).when(dao).customSearch(ArgumentMatchers.any(), ArgumentMatchers.isNull());
        if (!nonUp.isEmpty()) {
            Mockito.doReturn(Stream.of(up).map(this::host).collect(Collectors.toList())).when(dao).listBy(State.Up);
        }
    }

    private ManagementServerHostVO host(String ip) {
        ManagementServerHostVO host = new ManagementServerHostVO();
        host.setServiceIP(ip);
        return host;
    }

    @Test
    public void listNonUpStateMsIPsExcludesIpsThatAlsoHaveAnUpRecord() {
        mockIps(Arrays.asList("10.0.0.1", "10.0.0.1", "10.0.0.2"), "10.0.0.1", "10.0.0.3");
        Assert.assertEquals(Collections.singletonList("10.0.0.2"), dao.listNonUpStateMsIPs());
    }

    @Test
    public void listNonUpStateMsIPsKeepsIpsWithoutAnUpRecord() {
        mockIps(Arrays.asList("10.0.0.1", "10.0.0.2"));
        Assert.assertEquals(Arrays.asList("10.0.0.1", "10.0.0.2"), dao.listNonUpStateMsIPs());
    }

    @Test
    public void listNonUpStateMsIPsSkipsTheSecondQueryWhenAllServersAreUp() {
        mockIps(Collections.emptyList());
        Assert.assertTrue(dao.listNonUpStateMsIPs().isEmpty());
        Mockito.verify(dao, Mockito.never()).listBy(State.Up);
    }

    @Test
    public void listNonUpStateMsIPsReturnsAMutableList() {
        mockIps(Collections.singletonList("10.0.0.1"), "10.0.0.1");
        List<String> ips = dao.listNonUpStateMsIPs();
        ips.add("10.0.0.9");
        Assert.assertEquals(Collections.singletonList("10.0.0.9"), ips);
    }
}
