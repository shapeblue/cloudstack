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

package com.cloud.cluster;

import java.util.Arrays;

import org.apache.cloudstack.management.ManagementServerHost;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import com.cloud.cluster.dao.ManagementServerHostDao;

@RunWith(MockitoJUnitRunner.class)
public class ClusterManagerImplTest {
    @Mock
    ManagementServerHostDao mshostDao;

    @InjectMocks
    ClusterManagerImpl clusterManager = new ClusterManagerImpl();

    @Test
    public void testGetSelfNodeIP() {
        String ip = "1.2.3.4";
        ReflectionTestUtils.setField(clusterManager, "_clusterNodeIP", ip);
        Assert.assertEquals(ip, clusterManager.getSelfNodeIP());
    }

    @Test
    public void removeStaleRecordsWithSameIpRemovesOnlyOtherMsidsWithThisIp() {
        ReflectionTestUtils.setField(clusterManager, "_clusterNodeIP", "10.0.0.1");
        ReflectionTestUtils.setField(clusterManager, "_msId", 100L);
        ManagementServerHostVO stale = host(1L, 200L, "10.0.0.1");
        ManagementServerHostVO otherServer = host(2L, 300L, "10.0.0.2");
        ManagementServerHostVO self = host(3L, 100L, "10.0.0.1");
        Mockito.when(mshostDao.listBy(ManagementServerHost.State.Down)).thenReturn(Arrays.asList(stale, otherServer, self));

        clusterManager.removeStaleRecordsWithSameIp();

        Mockito.verify(mshostDao).remove(1L);
        Mockito.verify(mshostDao, Mockito.never()).remove(2L);
        Mockito.verify(mshostDao, Mockito.never()).remove(3L);
    }

    private ManagementServerHostVO host(long id, long msid, String ip) {
        ManagementServerHostVO host = new ManagementServerHostVO();
        host.setId(id);
        host.setMsid(msid);
        host.setServiceIP(ip);
        return host;
    }
}
