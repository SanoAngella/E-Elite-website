package com.elitemedical.backend.service.storage;

import org.springframework.web.multipart.MultipartFile;

/**
 * Abstraction over "where uploaded files live". The admin panel is the
 * only caller today (product images and spec sheets), and depends only on
 * this interface, never on the filesystem directly.
 *
 * The only implementation right now is {@link LocalFileStorageService},
 * which writes to local disk - fine for a single server, but files
 * wouldn't survive a redeploy on a host with an ephemeral filesystem
 * (most container-based PaaS platforms use one). To move to cloud storage
 * later, add a new implementation (e.g. "S3StorageService" using the AWS
 * SDK) and make it the one @Service picked up by Spring - nothing else in
 * the app has to change, since callers only ever depend on this interface.
 */
public interface StorageService {

    /**
     * Validates and saves the given file under a subdirectory (e.g.
     * "products/images"), returning the public URL it can be served from
     * (e.g. "/uploads/products/images/&lt;generated-name&gt;.jpg").
     */
    String store(MultipartFile file, String subdirectory);
}
