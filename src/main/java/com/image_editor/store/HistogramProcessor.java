package com.image_editor.store;

import java.awt.image.BufferedImage;

public class HistogramProcessor {

    private int[] computeHistogram(BufferedImage image){
        int[] histogram = new int[256];
        int width = image.getWidth();
        int height = image.getHeight();
        for(int y=0;y<height;y++){
            for(int x=0;x<width;x++){
                int pixel = image.getRGB(x, y);
                int r =pixel >>16 & 0xff;
                int g =pixel >>8 & 0xff;
                int b =pixel & 0xff;
                int grayscale = (r+g+b)/3;
                histogram[grayscale]++;
            }
        }
        return histogram;
    }
    public BufferedImage histogramEqualization(BufferedImage image) throws IllegalAccessException{
        if(image==null) throw new IllegalAccessException("image not loaded");
        int width = image.getWidth();
        int height = image.getHeight();
        int[] histogram = computeHistogram(image);

        int totalPixels = width*height;
        int[] cdf = new int[256];
        cdf[0] = histogram[0];
        for(int i=1;i<256;i++){
            cdf[i]=cdf[i-1]+histogram[i];
        }
        int[] equalizedArr = new int[256]; // stores (L-1) * summation values of intensities.
        for(int i =0 ;i< 256 ;i++){
            equalizedArr[i] = (cdf[i]*255)/totalPixels;
        }
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        for(int y=0;y<height;y++){
            for(int x=0;x<width;x++){
                int pixel = image.getRGB(x, y);
                int r = pixel >> 16 & 0xff;
                int g = pixel >> 8 & 0xff;
                int b = pixel & 0xff;
                int grayValue = (r+g+b)/3;
                int newIntensity = equalizedArr[grayValue];
                int newPixel = 0xff << 24 | newIntensity <<16 | newIntensity<<8| newIntensity;
                result.setRGB(x, y, newPixel);
            }
        }

        return result;

    }
}
