// SPDX-FileCopyrightText: 2026 Vulkan Technologies
// SPDX-License-Identifier: AGPL-3.0-or-later

package dev.talos.artifacts;

import java.util.Map;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
class MinioArtifactStoreContractTest extends ArtifactStoreContractTest {

	// MinIO deleted its own public images in September 2026; Chainguard still builds the server.
	// Keep this digest the same as the one in infra/docker-compose.dev.yml.
	private static final String IMAGE = "cgr.dev/chainguard/minio"
			+ "@sha256:c993248207127cc1e7d551822093bfc1c23b11b23fa27dea9b97544de95571b7";

	@Container
	static GenericContainer<?> minio = new GenericContainer<>(DockerImageName.parse(IMAGE))
			.withTmpFs(Map.of("/data", "rw"))
			.withEnv("MINIO_ROOT_USER", "test-access-key")
			.withEnv("MINIO_ROOT_PASSWORD", "test-secret-key")
			.withCommand("server", "/data")
			.withExposedPorts(9000)
			.waitingFor(Wait.forHttp("/minio/health/live").forPort(9000));

	@Override
	protected ArtifactStore store() {
		String endpoint = "http://" + minio.getHost() + ":" + minio.getMappedPort(9000);
		return new MinioArtifactStore(endpoint, "test-access-key", "test-secret-key", "talos-artifacts-test");
	}
}
