package com.image_editor.store;

import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.Random;

public class Filter {

    private static final int[][] lowPass3x3Mask = {
        {1,1,1},
        {1,1,1},
        {1,1,1}
    };
    private static final int[][] lowPass5x5Mask = {
        {1,1,1,1,1},
        {1,1,1,1,1},
        {1,1,1,1,1},
        {1,1,1,1,1},
        {1,1,1,1,1}
    };
    private static final int[][] sobelX = {
        {-1,0,1},
        {-2,0,2},
        {-1,0,1}
    };
    private static final int[][] sobelY = {
        {-1,-2,-1},
        {0,0,0},
        {1,2,1}
    };
    private static final int[][] laplacianMask = {
        {-1,-1,-1},
        {-1,8,-1},
        {-1,-1,-1}
    };

    private BufferedImage applyConvolution(BufferedImage image, int[][] mask , int divisor) throws IllegalAccessException{
        if(image == null) throw new IllegalAccessException("image not loaded");
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        int maskSize = mask.length;
        int offset = maskSize/2;

        for(int x = 0 ; x<width ; x++){
            for(int y =0;y< height; y++){
                int rSum = 0;
                int gSum = 0;
                int bSum = 0;

                for(int i = -offset ; i<= offset; i++){
                    for(int j = -offset ; j <=offset ; j++){

                        int xx = x + i;
                        int yy = y + j;
                        
                        if(xx<0 || xx>= width || yy<0 || yy>=height) continue;

                        int pixel = image.getRGB(xx, yy);

                        int r = (pixel >> 16) & 0xff;
                        int g = (pixel >> 8) & 0xff;
                        int b = pixel & 0xff;

                        int weight = mask[i+offset][j+offset];

                        rSum += r * weight;
                        gSum += g * weight;
                        bSum += b * weight;

                    }
                }
                if(divisor!=0){
                    rSum/=divisor;
                    gSum/=divisor;
                    bSum/=divisor;
                }

                rSum = Math.max(0, Math.min(255, rSum));
                gSum = Math.max(0, Math.min(255, gSum));
                bSum = Math.max(0, Math.min(255, bSum));

                int newPixel = (0xff<<24) | (rSum<<16) | (gSum<<8) | bSum;
                result.setRGB(x, y, newPixel);
            }
        }

        return result;
    }

    public BufferedImage apply3x3LowpassFilter(BufferedImage image) throws IllegalAccessException{
        BufferedImage editedImage = applyConvolution(image, lowPass3x3Mask, 9);
        return editedImage;
    }

    public BufferedImage apply5x5LowpassFilter(BufferedImage image) throws IllegalAccessException{
        BufferedImage editedImage = applyConvolution(image, lowPass5x5Mask, 25);
        return editedImage;
    }

    public BufferedImage applyLaplacianFilter(BufferedImage image) throws IllegalAccessException{
        BufferedImage filteredImage = applyConvolution(image, laplacianMask, 1);
        return filteredImage;
    }

    public BufferedImage applySobelFilter(BufferedImage image) throws IllegalAccessException{

        BufferedImage g_x  = applyConvolution(image, sobelX, 1);
        BufferedImage g_y  = applyConvolution(image, sobelY, 1);
        
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        for(int y =0;y< height;y++){
            for(int x =0;x<width ; x++){
                int pixelX = g_x.getRGB(x, y);
                int pixelY = g_y.getRGB(x, y);

                int rx = pixelX >> 16 & 0xff;
                int gx = pixelX >> 8 & 0xff;
                int bx = pixelX  & 0xff;

                int ry = pixelY >> 16 & 0xff;
                int gy = pixelY >> 8 & 0xff;
                int by = pixelY  & 0xff;

                int r = (int) Math.min(255, Math.sqrt((double)(rx*rx + ry*ry)));
                int g = (int) Math.min(255, Math.sqrt((double)(gx*gx + gy*gy)));
                int b = (int) Math.min(255, Math.sqrt((double)(bx*bx + by*by)));

                int newPixel = 0xff << 24 | r << 16 | g << 8 | b;
                result.setRGB(x, y, newPixel);
            }
        }
        return  result;

    }

    public BufferedImage addGaussianNoise(BufferedImage image, double sigma) throws IllegalAccessException {
        if(image==null) throw new IllegalAccessException("image not loaded");
        int width = image.getWidth();
        int height = image.getHeight();

        BufferedImage noisyImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        Random random = new Random();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                int rgb = image.getRGB(x, y);

                int r = (rgb >> 16) & 0xff;
                int g = (rgb >> 8) & 0xff;
                int b = rgb & 0xff;

                int noise = (int)(random.nextGaussian() * sigma);

                r = Math.max(0, Math.min(255, r+noise));
                g = Math.max(0, Math.min(255, g+noise));
                b = Math.max(0, Math.min(255, b+noise));

                int newRGB = 0xff << 24 | (r << 16) | (g << 8) | b;
                noisyImage.setRGB(x, y, newRGB);
            }
        }

        return noisyImage;
    }

    public BufferedImage applyMedianFilter(BufferedImage image) throws IllegalAccessException {
        if(image==null) throw new IllegalAccessException("image not loaded");
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        int[] rWindow = new int[9];
        int[] gWindow = new int[9];
        int[] bWindow = new int[9];

        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                int k = 0;

                for (int j = -1; j <= 1; j++) {
                    for (int i = -1; i <= 1; i++) {

                        int pixel = image.getRGB(x + i, y + j);

                        int r = (pixel >> 16) & 0xff;
                        int g = (pixel >> 8) & 0xff;
                        int b = pixel & 0xff;
                        rWindow[k] = r;
                        gWindow[k] = g;
                        bWindow[k] = b;

                        k++;
                    }
                }
                Arrays.sort(rWindow);
                Arrays.sort(gWindow);
                Arrays.sort(bWindow);
                int rMed = rWindow[4];
                int gMed = gWindow[4];
                int bMed = bWindow[4];

                int newRGB = 0xff<<24 | (rMed << 16) | (gMed << 8) | bMed;
                result.setRGB(x, y, newRGB);
            }
        }
        return result;
    }

    public BufferedImage applyUnsharpMask(BufferedImage image, double k) throws IllegalAccessException {

        BufferedImage blurred = applyConvolution(image, lowPass3x3Mask, 9);
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                int orig = image.getRGB(x, y);
                int blur = blurred.getRGB(x, y);

                int r1 = (orig >> 16) & 0xff;
                int g1 = (orig >> 8) & 0xff;
                int b1 = orig & 0xff;

                int r2 = (blur >> 16) & 0xff;
                int g2 = (blur >> 8) & 0xff;
                int b2 = blur & 0xff;

                int r = (int) Math.max(0, Math.min(255, r1+ k*(r1-r2)));
                int g = (int) Math.max(0, Math.min(255, g1+ k*(g1-g2)));
                int b = (int) Math.max(0, Math.min(255, b1+ k*(b1-b2)));

                int newRGB = 0xff<<24 | (r << 16) | (g << 8) | b;

                result.setRGB(x, y, newRGB);
            }
        }
        return result;
    }

}
