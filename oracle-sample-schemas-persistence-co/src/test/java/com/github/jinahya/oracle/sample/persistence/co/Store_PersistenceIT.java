package com.github.jinahya.oracle.sample.persistence.co;

/*-
 * #%L
 * co
 * %%
 * Copyright (C) 2024 - 2026 Jinahya, Inc.
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */

import com.github.jinahya.oracle.sample.persistence.shared._Entity_PersistenceIT;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.concurrent.ThreadLocalRandom;

import static com.github.jinahya.oracle.sample.persistence.co.__PersistenceIT_Utils.applyEntityManagerInTransactionAndRollback_;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assumptions.assumeThat;

/**
 * Verifies the mappings of {@link Store} against the installed {@code CO} schema.
 *
 * @author Jin Kwon &lt;onacit_at_gmail.com&gt;
 */
@Slf4j
class Store_PersistenceIT
        extends _Entity_PersistenceIT<Store, Long> {

    // ---------------------------------------------------------------------------------------------
    Store_PersistenceIT() {
        super(Store.class, Long.class, __PersistenceIT_Utils.PERSISTENCE_UNIT_NAME);
    }

    // ---------------------------------------------------------------------------------------------
    @Override
    protected void randomEntityInstanceSelected__(final EntityManagerFactory entityManagerFactory,
                                                  final EntityManager entityManager,
                                                  final Store entityInstance) {
        super.randomEntityInstanceSelected__(entityManagerFactory, entityManager, entityInstance);
        // saves LOGO, if any, to target
        final var logo = entityInstance.getLogo();
        if (logo == null) {
            log.debug("no logo: {}", entityInstance);
            return;
        }
        final var path = ___Content_TestUtils.save(
                logo,
                ___Content_TestUtils.name(Store.TABLE_NAME, entityInstance.getStoreId(),
                                          Store.COLUMN_NAME_LOGO) + "." +
                ___Content_TestUtils.extension(entityInstance.getLogoMimeType())
        );
        log.debug("logo saved to {}", path.toAbsolutePath());
    }

    // ---------------------------------------------------------------------------------------------
    @DisplayName("LOGO")
    @Nested
    class LogoTest {

        @DisplayName("a logo written reads back equal")
        @Test
        void __RoundTrip() {
            final Long id;
            {
                final var optional = selectRandomEntityId_();
                assumeThat(optional).isNotEmpty();
                id = optional.get();
            }
            final var bytes = new byte[1024];
            ThreadLocalRandom.current().nextBytes(bytes);
            applyEntityManagerInTransactionAndRollback_(emf -> em -> {
                final var store = em.find(targetClass, id);
                store.setLogo(bytes);
                store.setLogoMimeType("application/octet-stream");
                em.flush();
                em.clear();
                final var read = em.find(targetClass, id);
                assertThat(read.getLogo()).isEqualTo(bytes);
                assertThat(read.getLogoMimeType()).isEqualTo("application/octet-stream");
                return null;
            });
        }
    }
}
