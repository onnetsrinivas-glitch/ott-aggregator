package com.onnet.onstream.prod.sanitize.validate;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.net.URLConnection;
import java.time.LocalDateTime;

import javax.imageio.ImageIO;

import org.apache.batik.transcoder.TranscoderException;
import org.apache.batik.transcoder.TranscoderInput;
import org.apache.batik.transcoder.TranscoderOutput;
import org.apache.batik.transcoder.image.ImageTranscoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;

import com.onnet.onstream.prod.dto.ImageVo;

@Controller
public class ImageValidate {

	private Logger logger = LoggerFactory.getLogger(this.getClass());

	public ImageVo validateImage(String type, String imagePath, String lang) {
		try {
			if (imagePath == null || imagePath.isEmpty() || type == null || type.isEmpty()) {
				return null;
			}
			URL url = new URL(imagePath);
			if (imagePath.contains(".svg")) {
				return validateSVGImage(url, type, imagePath, lang);
			}
			BufferedImage image = ImageIO.read(url);

			if (image == null) {
				logger.info("Invalid image file: {}", imagePath);
				return null;
			}

			int width = image.getWidth();
			int height = image.getHeight();

			return new ImageVo(width == height && !type.equals("logo") ? type + "-square" : type, width, height,
					imagePath, lang, LocalDateTime.now(), LocalDateTime.now());
		} catch (IOException e) {
			logger.info("Invalid image file: {}", imagePath);
			return null;
		}
	}

	private ImageVo validateSVGImage(URL url, String type, String imagePath, String lang) {
		try {
			if (url == null) {
				return null;
			}
			URLConnection connection = url.openConnection();
			connection.setConnectTimeout(1000); // 1 second
			connection.setReadTimeout(1000); // 1 second

			TranscoderInput input = new TranscoderInput(connection.getInputStream());
			DimensionTranscoder transcoder = new DimensionTranscoder();
			transcoder.transcode(input, null);

			int width = transcoder.getWidth();
			int height = transcoder.getHeight();
			return new ImageVo(type, width, height, imagePath, lang, LocalDateTime.now(), LocalDateTime.now());
		} catch (NullPointerException | IOException | TranscoderException e) {
			logger.info("Invalid image file (SVG): {}", url);
			return null;
		}
	}

	private static class DimensionTranscoder extends ImageTranscoder {
		private int width;
		private int height;

		@Override
		public BufferedImage createImage(int w, int h) {
			this.width = w;
			this.height = h;
			return null;
		}

		@Override
		public void writeImage(BufferedImage img, TranscoderOutput out) {
		}

		public int getWidth() {
			return width;
		}

		public int getHeight() {
			return height;
		}
	}
//
//	public boolean validateDeeplink(String deeplink) {
//		if (deeplink == null || deeplink.isEmpty()) {
//			logger.warn("Deeplink is null or empty");
//			return false;
//		}
//
//		try {
//			URL url = new URL(deeplink);
//			HttpURLConnection connection = (HttpURLConnection) url.openConnection();
//			connection.setRequestProperty("User-Agent",
//					"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");
//
//			try {
//				connection.setRequestMethod("HEAD");
//				connection.setConnectTimeout(3000);
//				connection.setReadTimeout(3000);
//				int responseCode = connection.getResponseCode();
//
//				if (responseCode == HttpURLConnection.HTTP_NOT_FOUND) {
//					logger.warn("Deeplink returned Not Found (404): {}", deeplink);
//					return false;
//				}
//				return true;
//			} catch (ProtocolException e) {
//				logger.debug("HEAD method not supported, trying GET");
//			}
//			connection = (HttpURLConnection) url.openConnection();
//			connection.setRequestMethod("GET");
//			connection.setRequestProperty("User-Agent",
//					"Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");
//			connection.setConnectTimeout(3000);
//			connection.setReadTimeout(3000);
//			connection.setInstanceFollowRedirects(true);
//
//			int responseCode = connection.getResponseCode();
//			if (responseCode == HttpURLConnection.HTTP_NOT_FOUND) {
//				logger.warn("Deeplink returned Not Found (404): {}", deeplink);
//				return false;
//			}
//			return true;
//
//		} catch (MalformedURLException e) {
//			logger.warn("Invalid deeplink format: {}", deeplink);
//			return true;
//		} catch (IOException e) {
//			logger.warn("Unable to reach deeplink: {}", deeplink);
//			return true;
//		}
//	}

}
