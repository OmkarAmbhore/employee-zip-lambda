package com.omkar.lambda;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;

import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.core.sync.RequestBody;

public class ZipExtractionLambda implements RequestHandler<Map<String, Object>, String> {

	private final S3Client s3Client = S3Client.builder().build();

	@Override
	public String handleRequest(Map<String, Object> input, Context context) {

		System.out.println("Lambda called successfully!");

		try {

			// 1. Get S3 event records
			List<Map<String, Object>> records = (List<Map<String, Object>>) input.get("Records");

			Map<String, Object> record = records.get(0);

			// 2. Get S3 information
			Map<String, Object> s3 = (Map<String, Object>) record.get("s3");

			Map<String, Object> bucket = (Map<String, Object>) s3.get("bucket");

			Map<String, Object> object = (Map<String, Object>) s3.get("object");

			// 3. Get bucket name
			String bucketName = (String) bucket.get("name");

			// 4. Get uploaded object name
			String objectKey = (String) object.get("key");

			objectKey = URLDecoder.decode(objectKey, StandardCharsets.UTF_8);

			System.out.println("Bucket: " + bucketName);
			System.out.println("ZIP file: " + objectKey);

			// 5. Download ZIP from S3
			GetObjectRequest getRequest = GetObjectRequest.builder().bucket(bucketName).key(objectKey).build();

			try (ResponseInputStream<GetObjectResponse> response = s3Client.getObject(getRequest)) {

				System.out.println("ZIP downloaded successfully!");
				System.out.println("ZIP size: " + response.response().contentLength() + " bytes");

				// 6. Extract ZIP
				try (ZipInputStream zipInputStream = new ZipInputStream(response)) {

					ZipEntry entry;

					while ((entry = zipInputStream.getNextEntry()) != null) {

						if (entry.isDirectory()) {
							zipInputStream.closeEntry();
							continue;
						}

						String fileName = entry.getName();

						System.out.println("Extracting file: " + fileName);

						// Read extracted file into memory
						ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

						byte[] buffer = new byte[8192];

						int bytesRead;

						while ((bytesRead = zipInputStream.read(buffer)) != -1) {

							outputStream.write(buffer, 0, bytesRead);
						}

						byte[] fileBytes = outputStream.toByteArray();

						// 7. Destination key
						String destinationKey = "extracted/" + fileName;

						// 8. Upload extracted file to S3
						PutObjectRequest putRequest = PutObjectRequest.builder().bucket(bucketName).key(destinationKey)
								.build();

						s3Client.putObject(putRequest, RequestBody.fromBytes(fileBytes));

						System.out.println("Uploaded to S3: " + destinationKey);

						zipInputStream.closeEntry();
					}
				}
			}

			return "ZIP extracted and files uploaded successfully";

		} catch (Exception e) {

			System.out.println("Error processing ZIP");

			e.printStackTrace();

			return "Error: " + e.getMessage();
		}
	}
}