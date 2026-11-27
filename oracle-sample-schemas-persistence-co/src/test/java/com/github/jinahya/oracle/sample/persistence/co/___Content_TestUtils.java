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

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;

/**
 * Saves the content of a {@code BLOB} column of a selected row to a file of {@code target}, as the
 * {@code *_PersistenceIT} classes of the sibling {@code db2-sample-database-persistence} do, so that
 * it can be looked at.
 */
@SuppressWarnings({
        "java:S101" // Class names should comply with a naming convention
})
final class ___Content_TestUtils {

    /**
     * Returns the base name, {@code <TABLE>_<ID>_<COLUMN>}, of the file saved for the specified
     * column of the row of the specified id.
     *
     * @param table  the name of the table.
     * @param id     the identifier of the row.
     * @param column the name of the column.
     * @return the base name of the file.
     */
    static String name(final String table, final Object id, final String column) {
        return table + "_" + String.valueOf(id).strip() + "_" + column;
    }

    /**
     * Returns the file extension for the specified media type: its subtype, without a suffix or a
     * parameter ({@code png} for {@code image/png}, {@code svg} for {@code image/svg+xml});
     * {@code bin} when there is none.
     *
     * @param mimeType the media type; may be {@code null}.
     * @return the file extension for the {@code mimeType}.
     */
    static String extension(final String mimeType) {
        if (mimeType == null || mimeType.indexOf('/') < 0) {
            return "bin";
        }
        final var subtype = mimeType.substring(mimeType.indexOf('/') + 1)
                .split("[;+]", 2)[0]
                .strip()
                .toLowerCase(Locale.ROOT);
        return subtype.matches("[a-z0-9.-]+") ? subtype : "bin";
    }

    /**
     * Saves the specified bytes to the specified file of {@code target}.
     *
     * @param bytes the bytes to save.
     * @param name  the name of the file.
     * @return the path of the file.
     */
    static Path save(final byte[] bytes, final String name) {
        Objects.requireNonNull(bytes, "bytes is null");
        final var path = Path.of("target", Objects.requireNonNull(name, "name is null"));
        try {
            Files.write(path, bytes);
        } catch (final IOException ioe) {
            throw new UncheckedIOException("failed to save to " + path, ioe);
        }
        return path;
    }

    // ---------------------------------------------------------------------------------------------
    private ___Content_TestUtils() {
        throw new AssertionError("instantiation is not allowed");
    }
}
