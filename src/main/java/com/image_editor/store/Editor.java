package com.image_editor.store;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

public class Editor {
    private BufferedImage img = null;
    private BufferedImage originalImg = null;
    private BufferedImage resultImage = null;
    private BufferedImage secondImage = null;
    private int imgWidth ;
    private int imgHeight ;

    //selection info
    private boolean selectionActive;
    private int selectStartX ;
    private int selectStartY ;
    private int selectWidth;
    private int selectHeight;

    private final Filter filter = new Filter();
    private final HistogramProcessor histogramProcessor = new HistogramProcessor();


    public void loadImage(File file) throws IOException{
        BufferedImage loaded = ImageIO.read(file);
        originalImg = copyImage(loaded);
        this.setImage(loaded);
        disableSelection();
    }
    public void loadSecondImage(File file) throws IOException{
        BufferedImage loaded = ImageIO.read(file);
        this.secondImage = loaded;
    }
    public void setImage(BufferedImage img){
        this.img = img;
        this.resultImage = img;
        this.imgHeight = img.getHeight();
        this.imgWidth = img.getWidth();
    }
    private BufferedImage copyImage(BufferedImage source) {
        BufferedImage copy = new BufferedImage(
            source.getWidth(),
            source.getHeight(),
            source.getType()
        );

        for(int y = 0; y < source.getHeight(); y++) {
            for(int x = 0; x < source.getWidth(); x++) {
                copy.setRGB(x, y, source.getRGB(x, y));
            }
        }

        return copy;
    }
    public BufferedImage getImage(){
        return this.img;
    }
    public BufferedImage getSecondImage(){
        return this.secondImage;
    }

    public void restoreImage(){
        if(originalImg!=null){
            setImage(copyImage(originalImg));
            disableSelection();
        }
    }
    //selection and cropping methods in editor
    public void enableSelection(int x, int y , int width, int height){
        selectionActive = true;
        selectStartX = x;
        selectStartY = y;
        selectWidth = Math.min(width, imgWidth-x);
        selectHeight = Math.min(height, imgHeight-y);
        System.out.println("Selection enabled");
    }
    public void cropImage(int x,int y,int width,int height){
        width = Math.min(width, imgWidth - x);
        height = Math.min(height, imgHeight - y);
        BufferedImage croppedImage = img.getSubimage(x, y, width, height);
        this.setImage(croppedImage);
        resultImage = null;
    }
    public void disableSelection(){
        selectionActive = false;
        selectStartX = 0;
        selectStartY = 0;
        selectWidth =0;
        selectHeight =0;
        System.out.println("Selection disabled");
    }
    

    public BufferedImage grayscaleImage() throws IllegalAccessException{
        if(this.img == null){
            throw new IllegalAccessException("image has not been loaded and set");
        }
        resultImage =  new BufferedImage(imgWidth, imgHeight, BufferedImage.TYPE_INT_ARGB);

        int procX = selectionActive?selectStartX:0;
        int procY = selectionActive?selectStartY:0;
        int procWidth = selectionActive?selectWidth:imgWidth;
        int procHeight = selectionActive?selectHeight:imgHeight;

        for (int i = procX; i < procX+ procWidth; i++) {
            for(int j = procY;j< procY+ procHeight; j++){
                int pixel = img.getRGB(i, j);
                int a = (pixel >> 24) & 0xff;
                int r = (pixel >> 16) & 0xff;
                int g = (pixel >> 8) & 0xff;
                int b = pixel & 0xff;
                int avg = (r + g + b) / 3;
                pixel = (a << 24) | (avg << 16) | (avg << 8) | avg;
                resultImage.setRGB(i, j, pixel);
            }            
        }
        this.setImage(resultImage);
        return resultImage;
    }
    public BufferedImage addConstantImage(BufferedImage image,int value,boolean respectSelection) throws IllegalAccessException{
        
        if(image==null){
            throw new IllegalArgumentException("image cannot be null");
        }
        
        int width = image.getWidth();
        int height = image.getHeight();

        resultImage = copyImage(image);

        int startX = 0;
        int startY = 0;
        int endX = width;
        int endY = height;

        //to apply the processing in the selected area instead
        if (respectSelection && selectionActive) {
            startX = selectStartX;
            startY = selectStartY;
            endX = selectStartX + selectWidth;
            endY = selectStartY + selectHeight;
        }

        for (int y = startY; y < endY; y++) {
            for (int x = startX; x < endX; x++) {

                int pixel = image.getRGB(x, y);

                int a = (pixel >> 24) & 0xff;
                int r = (pixel >> 16) & 0xff;
                int g = (pixel >> 8) & 0xff;
                int b = pixel & 0xff;

                r = (int)Math.max(0, Math.min(255, r + value));
                g = (int)Math.max(0, Math.min(255, g + value));
                b = (int)Math.max(0, Math.min(255, b + value));

                int newPixel = (a << 24) | (r << 16) | (g << 8) | b;

                resultImage.setRGB(x, y, newPixel);
            }
        }

        return resultImage;
    }
    public BufferedImage multiplyConstantImage(BufferedImage image,double value,boolean respectSelection) {

        if(image==null){
            throw new IllegalArgumentException("image cannot be null");
        }

        int width = image.getWidth();
        int height = image.getHeight();

        resultImage = copyImage(image);

        int startX = 0;
        int startY = 0;
        int endX = width;
        int endY = height;

        //to apply the processing in the selected area instead
        if (respectSelection && selectionActive) {
            startX = selectStartX;
            startY = selectStartY;
            endX = selectStartX + selectWidth;
            endY = selectStartY + selectHeight;
        }

        for (int y = startY; y < endY; y++) {
            for (int x = startX; x < endX; x++) {

                int pixel = image.getRGB(x, y);

                int a = (pixel >> 24) & 0xff;
                int r = (pixel >> 16) & 0xff;
                int g = (pixel >> 8) & 0xff;
                int b = pixel & 0xff;

                r = (int)Math.max(0, Math.min(255, r * value));
                g = (int)Math.max(0, Math.min(255, g * value));
                b = (int)Math.max(0, Math.min(255, b * value));

                int newPixel = (a << 24) | (r << 16) | (g << 8) | b;

                resultImage.setRGB(x, y, newPixel);
            }
        }

        return resultImage;
    }
    
    public BufferedImage addImages(BufferedImage img1, BufferedImage img2) {

        if (img1 == null || img2 == null) {
            throw new IllegalArgumentException("Images cannot be null");
        }

        if (img1.getWidth() != img2.getWidth() ||
            img1.getHeight() != img2.getHeight()) {
            throw new IllegalArgumentException("Images must have the same dimensions");
        }

        int width = img1.getWidth();
        int height = img1.getHeight();

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                int p1 = img1.getRGB(x, y);
                int p2 = img2.getRGB(x, y);

                int r = Math.min(255, ((p1 >> 16) & 0xff) + ((p2 >> 16) & 0xff));
                int g = Math.min(255, ((p1 >> 8) & 0xff) + ((p2 >> 8) & 0xff));
                int b = Math.min(255, (p1 & 0xff) + (p2 & 0xff));

                int pixel = (0xff << 24) | (r << 16) | (g << 8) | b;

                result.setRGB(x, y, pixel);
            }
        }

        return result;
    }

    public BufferedImage applyVisibleWatermark(BufferedImage img1, BufferedImage img2 ,double alpha) throws IllegalAccessException {

        if(img1 == null || img2 == null)
            throw new IllegalAccessException("Images not loaded");

        if(img1.getWidth() != img2.getWidth() || img1.getHeight() != img2.getHeight())
            throw new IllegalAccessException("Image sizes must match");

        BufferedImage basePart = copyImage(img1);
        BufferedImage watermarkPart = copyImage(img2);

        // multiply images
        basePart = multiplyConstantImage(basePart, (1-alpha), false);
        watermarkPart = multiplyConstantImage(watermarkPart, alpha, false);

        BufferedImage blended = addImages(basePart, watermarkPart);

        
        BufferedImage result = copyImage(img1);
        for(int y=0; y<img1.getHeight(); y++){
            for(int x=0; x<img2.getWidth(); x++){
                result.setRGB(x,y, blended.getRGB(x,y));
            }
        }
        return result;
    }

    public BufferedImage applyInvisibleWatermark(BufferedImage img1, BufferedImage img2) throws IllegalAccessException {
        if(img1 == null || img2 == null ){
            throw new IllegalAccessException("Images not loaded");
        }
        if(img1.getWidth() != img2.getWidth() || img1.getHeight() != img2.getHeight()){
            throw new IllegalAccessException("Images sizes must match");
        }

        int width = img1.getWidth();
        int height = img1.getHeight();

        BufferedImage result  = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for(int x =0 ; x < width ;x++){
            for(int y=0;y< height; y++){
                int basePixel = img1.getRGB(x, y);
                int watermarkPixel = img2.getRGB(x, y);
                int rWm = watermarkPixel >> 16 & 0xff;
                int gWm = watermarkPixel >> 8 & 0xff;
                int bWm = watermarkPixel & 0xff;
                int grayWm = (rWm + gWm + bWm)/3;
                
                int lsb = grayWm>128?1:0;
                int newPixel = (basePixel & 0xfffffffe) | lsb ;
                result.setRGB(x, y, newPixel);
            }
        }
        return result;
    }

    public BufferedImage extractWatermark(BufferedImage image) throws IllegalAccessException{
        if(image == null ){
            throw new IllegalAccessException("image not loaded");
        }
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for(int x = 0; x< width ;x++){
            for(int y =0;y<height;y++){
                int pixel = image.getRGB(x, y);
                int lsb = pixel & 1;
                int color = (lsb == 1) ? 255:0;
                int newPixel = (0xff << 24) | (color<< 16) | (color <<8)| (color ) ;
                result.setRGB(x, y, newPixel);
            }
        }
        return result;
    }

    public BufferedImage applyBinaryThresholding(BufferedImage image) throws IllegalAccessException{
        if(image == null ){
            throw new IllegalAccessException("image not loaded");
        }
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for(int x =0;x<width;x++){
            for(int y=0;y<height;y++){
                int pixel = image.getRGB(x, y);
                int r = (pixel >> 16) & 0xff;
                int g = (pixel >> 8) & 0xff;
                int b = (pixel) & 0xff;
                int grayscale = (r + g + b)/3;
                int newIntensity = grayscale >= 128? 255:0;
                int newPixel = 0xff << 24 | (newIntensity<<16) | (newIntensity << 8) | (newIntensity);
                result.setRGB(x, y, newPixel);
            }
        }
        return result;
    }

    public BufferedImage contrastStretch(BufferedImage image) throws IllegalAccessException {
        if (image==null) throw new IllegalAccessException("image not loaded");
        int width = image.getWidth();
        int height = image.getHeight();

        int minR = 255, minG = 255, minB = 255;
        int maxR = 0, maxG = 0, maxB = 0;

        // Find min and max for each channel
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                int pixel = image.getRGB(x, y);
                int r = (pixel >> 16) & 0xff;
                int g = (pixel >> 8) & 0xff;
                int b = pixel & 0xff;
                if (r < minR) minR = r;
                if (r > maxR) maxR = r;
                if (g < minG) minG = g;
                if (g > maxG) maxG = g;
                if (b < minB) minB = b;
                if (b > maxB) maxB = b;
            }
        }

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        // Apply contrast stretching
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                int pixel = image.getRGB(x, y);

                int r = (pixel >> 16) & 0xff;
                int g = (pixel >> 8) & 0xff;
                int b = pixel & 0xff;

                int newR = (r - minR) * 255 / (maxR - minR);
                int newG = (g - minG) * 255 / (maxG - minG);
                int newB = (b - minB) * 255 / (maxB - minB);

                int newRGB = 0xff << 24 | (newR << 16) | (newG << 8) | newB;

                result.setRGB(x, y, newRGB);
            }
        }
        System.out.println("Min/Max: R(" + minR + "," + maxR + ") G(" + minG + "," + maxG + ") B(" + minB + "," + maxB + ")");
        return result;
    }

    public BufferedImage applyLowPass3x3(BufferedImage image) throws IllegalAccessException{
        BufferedImage filteredImage = filter.apply3x3LowpassFilter(image);
        return filteredImage;
    }
    public BufferedImage applyLowPass5x5(BufferedImage image) throws IllegalAccessException{
        BufferedImage filteredImage = filter.apply5x5LowpassFilter(image);
        return filteredImage;
    }
    public BufferedImage applySobelFilter(BufferedImage image) throws IllegalAccessException{
        BufferedImage filteredImage = filter.applySobelFilter(image);
        return filteredImage;
    }
    public BufferedImage applyLaplacianFilter(BufferedImage image) throws IllegalAccessException{
        BufferedImage filteredImage = filter.applyLaplacianFilter(image);
        return filteredImage;
    }
    public BufferedImage addGaussianNoise(BufferedImage image) throws IllegalAccessException{
        BufferedImage noisyImage = filter.addGaussianNoise(image, 20);
        return noisyImage;
    }
    public BufferedImage applyMedianFilter(BufferedImage image) throws IllegalAccessException{
        BufferedImage filteredImage = filter.applyMedianFilter(image);
        return filteredImage;
    }
    public BufferedImage applyUnsharpMask(BufferedImage image) throws IllegalAccessException{
        BufferedImage sharpenedImage = filter.applyUnsharpMask(image, 1.5);
        return sharpenedImage;
    }

    public BufferedImage applyHistogramEqualization(BufferedImage image) throws IllegalAccessException{
        BufferedImage processedImage = histogramProcessor.histogramEqualization(image);
        return processedImage;
    }



}
