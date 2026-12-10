/*
 * Copyright (c) 2026, WSO2 LLC. (http://www.wso2.org)
 *
 * WSO2 LLC. licenses this file to you under the Apache License,
 * Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */

package io.ballerina.stdlib.io.nativeimpl;

import io.ballerina.stdlib.io.utils.IOConstants;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;

/**
 * The unit test of reading all the remaining bytes of a stream in ByteChannelUtils.
 */
public class ByteChannelUtilsTest {

    private static final int CONTENT_SIZE = 40000;

    @DataProvider(name = "reportedSizes")
    public Object[][] reportedSizes() {

        return new Object[][]{
                {CONTENT_SIZE},
                {0},
                {CONTENT_SIZE + 500},
                {CONTENT_SIZE - 500},
                {CONTENT_SIZE - 1}
        };
    }

    @Test(description = "Read all bytes when the stream reports an exact, unknown, too large or too small size",
            dataProvider = "reportedSizes")
    public void readRemainingBytes(int reportedSize) throws IOException {

        byte[] content = createContent();
        SizeReportingStream stream = new SizeReportingStream(content, reportedSize);
        byte[] result = ByteChannelUtils.readRemainingBytes(stream);
        Assert.assertEquals(result, content);
        Assert.assertTrue(stream.largestReadLength <= IOConstants.CHANNEL_BUFFER_SIZE,
                "Requested a read of " + stream.largestReadLength + " bytes at once");
    }

    @Test(description = "Read all bytes of an empty stream")
    public void readRemainingBytesOfEmptyStream() throws IOException {

        byte[] result = ByteChannelUtils.readRemainingBytes(new SizeReportingStream(new byte[0], 0));
        Assert.assertEquals(result.length, 0);
    }

    @Test(description = "Read all bytes when the stream grows with 0xFF at the reported size boundary")
    public void readRemainingBytesWith0xFFAtBoundary() throws IOException {

        byte[] oneExtra = new byte[]{1, 2, (byte) 0xFF};
        Assert.assertEquals(ByteChannelUtils.readRemainingBytes(new SizeReportingStream(oneExtra, 2)), oneExtra);

        byte[] manyExtra = new byte[]{1, 2, (byte) 0xFF, 3, 4};
        Assert.assertEquals(ByteChannelUtils.readRemainingBytes(new SizeReportingStream(manyExtra, 2)), manyExtra);
    }

    private static byte[] createContent() {

        byte[] content = new byte[CONTENT_SIZE];
        for (int i = 0; i < CONTENT_SIZE; i++) {
            content[i] = (byte) i;
        }
        return content;
    }

    private static class SizeReportingStream extends ByteArrayInputStream {

        private static final int MAX_BYTES_PER_READ = 1000;
        private final int reportedSize;
        private int largestReadLength = 0;

        SizeReportingStream(byte[] content, int reportedSize) {

            super(content);
            this.reportedSize = reportedSize;
        }

        @Override
        public synchronized int available() {

            return reportedSize;
        }

        @Override
        public synchronized int read() {

            largestReadLength = Math.max(largestReadLength, 1);
            return super.read();
        }

        @Override
        public synchronized int read(byte[] bytes, int offset, int length) {

            largestReadLength = Math.max(largestReadLength, length);
            return super.read(bytes, offset, Math.min(length, MAX_BYTES_PER_READ));
        }
    }
}
