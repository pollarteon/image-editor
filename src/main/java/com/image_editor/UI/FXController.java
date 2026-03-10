package com.image_editor.UI;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import com.image_editor.store.Editor;

import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;

public class FXController {

    @FXML private ImageView imageView;
    @FXML private StackPane imagePane;
    @FXML private ScrollPane imageScrollPane;
    @FXML private TextField xField;
    @FXML private TextField yField;
    @FXML private TextField widthField;
    @FXML private TextField heightField;
    @FXML private  TextField constantAddField;
    @FXML private TextField multiplyConstantField;
    @FXML private TextField watermarkAlphaField;

    // @FXML private Button enableSelectionButton;
    // @FXML private Button applyCropButton;
    // @FXML private Button disableSelectionButton;

    private final Editor editor = new Editor();

    @FXML
    public void initialize() {
        
        imagePane.setAlignment(Pos.CENTER);
        imageScrollPane.setFitToWidth(true);
        imageScrollPane.setFitToHeight(true);
        imageView.setPreserveRatio(true);
        imageView.fitHeightProperty().bind(imageScrollPane.heightProperty());
        imageView.fitWidthProperty().bind(imageScrollPane.widthProperty());
    }

    

    

    //UI selection and cropping
    @FXML
    public void handleEnableSelection(){
        int x = Integer.parseInt(xField.getText());
        int y = Integer.parseInt(yField.getText());
        int width = Integer.parseInt(widthField.getText());
        int height = Integer.parseInt(heightField.getText());
        editor.enableSelection(x, y, width, height);
    }
    @FXML
    public void handleCrop(){
        int x = Integer.parseInt(xField.getText());
        int y = Integer.parseInt(yField.getText());
        int width = Integer.parseInt(widthField.getText());
        int height = Integer.parseInt(heightField.getText());
        editor.cropImage(x,y,width,height);
        updateImageView();
    }

    @FXML
    public void handleDisableSelection(){
        editor.disableSelection();
    }

    // small image processings
    @FXML
    public void handleGrayscale() throws IllegalAccessException{
        editor.grayscaleImage();
        updateImageView();
    }

    @FXML
    public void handleAddConstant() throws IllegalAccessException{
        BufferedImage imageToBeEdited = editor.getImage();
        int constant = Integer.parseInt( constantAddField.getText());
        BufferedImage editedImage = editor.addConstantImage(imageToBeEdited,constant,true);
        editor.setImage(editedImage);
        updateImageView();
    }

    @FXML
    public void handleMultiplyConstant() throws IllegalAccessException{
        BufferedImage imageToBeEdited = editor.getImage();
        double constant= Double.parseDouble(multiplyConstantField.getText());
        BufferedImage editedImage = editor.multiplyConstantImage(imageToBeEdited,constant,true);
        editor.setImage(editedImage);
        updateImageView();
    }

    @FXML
    public void handleRestore(){
        editor.restoreImage();
        updateImageView();
    }

    @FXML
    public void handleOpenImage(ActionEvent e) throws IOException{
        FileChooser fileChooser = new FileChooser();
        File file = fileChooser.showOpenDialog(null);

        if(file!=null){
            editor.loadImage(file);
            updateImageView();
        }
    }

    
    private void handleOpenSecondImage() throws IOException{
       FileChooser fileChooser = new FileChooser();
        File file = fileChooser.showOpenDialog(null);

        if(file!=null){
            editor.loadSecondImage(file);
        } 
    }
    @FXML
    public void handleVisibleWatermark(ActionEvent e) throws IOException,IllegalAccessException{
        handleOpenSecondImage();
        BufferedImage baseImage = editor.getImage();
        BufferedImage watermarkImage = editor.getSecondImage();
        double alpha = Double.parseDouble(watermarkAlphaField.getText());
        BufferedImage editedImage =  editor.applyVisibleWatermark(baseImage, watermarkImage, alpha); 
        editor.setImage(editedImage);
        updateImageView();
    }

    @FXML
    public void handleHiddenWatermark(ActionEvent e) throws IllegalAccessException,IOException{
        handleOpenSecondImage();
        BufferedImage baseImage = editor.getImage();
        BufferedImage watermarkImage = editor.getSecondImage();
        BufferedImage editedImage = editor.applyInvisibleWatermark(baseImage, watermarkImage);
        editor.setImage(editedImage);
        updateImageView();
    }

    @FXML
    public void handleExtractWatermark(ActionEvent e) throws IllegalAccessException{
        BufferedImage image = editor.getImage();
        BufferedImage extractedWatermark = editor.extractWatermark(image);
        editor.setImage(extractedWatermark);
        updateImageView();
    }

    @FXML
    public void applyBinaryThresholding(ActionEvent e) throws IllegalAccessException{
        BufferedImage image = editor.getImage();
        BufferedImage editedImage = editor.applyBinaryThresholding(image);
        editor.setImage(editedImage);
        updateImageView();
    }

    @FXML
    public void handle3x3LowPassFilter(ActionEvent e)throws IllegalAccessException{
        BufferedImage image = editor.getImage();
        BufferedImage filteredImage = editor.applyLowPass3x3(image);
        editor.setImage(filteredImage);
        updateImageView();
    }
    @FXML
    public void handle5x5LowPassFilter(ActionEvent e)throws IllegalAccessException{
        BufferedImage image = editor.getImage();
        BufferedImage filteredImage = editor.applyLowPass5x5(image);
        editor.setImage(filteredImage);
        updateImageView();
    }

    @FXML
    public void handleSobelFilter(ActionEvent e)throws IllegalAccessException{
        BufferedImage image = editor.getImage();
        BufferedImage filteredImage  =editor.applySobelFilter(image);
        editor.setImage(filteredImage);
        updateImageView();
    }
    @FXML
    public void handleLaplacianFilter(ActionEvent e)throws IllegalAccessException{
        BufferedImage image = editor.getImage();
        BufferedImage filteredImage  =editor.applyLaplacianFilter(image);
        editor.setImage(filteredImage);
        updateImageView();
    }

    @FXML
    public void addGaussianNoise(ActionEvent e) throws IllegalAccessException{
        BufferedImage image = editor.getImage();
        BufferedImage noisyImage = editor.addGaussianNoise(image);
        editor.setImage(noisyImage);
        updateImageView();
    }
    @FXML
    public void handleMedianFilter(ActionEvent e) throws IllegalAccessException{
        BufferedImage image = editor.getImage();
        BufferedImage filteredImage = editor.applyMedianFilter(image);
        editor.setImage(filteredImage);
        updateImageView();
    }
    @FXML
    public void handleUnsharpMask(ActionEvent e) throws IllegalAccessException{
        BufferedImage image = editor.getImage();
        BufferedImage filteredImage = editor.applyUnsharpMask(image);
        editor.setImage(filteredImage);
        updateImageView();
    }
    @FXML
    public void handleHistogramEqualization(ActionEvent e) throws IllegalAccessException{
        BufferedImage image = editor.getImage();
        BufferedImage processedImage = editor.applyHistogramEqualization(image);
        editor.setImage(processedImage);
        updateImageView();
    }
    @FXML
    public void handleContrastStretch(ActionEvent e) throws IllegalAccessException{
        BufferedImage image = editor.getImage();
        BufferedImage processedImage = editor.contrastStretch(image);
        editor.setImage(processedImage);
        updateImageView();
    }

    

    @FXML
    public void handleSaveImage(ActionEvent e) throws IOException{
        BufferedImage imageToBeSaved = editor.getImage();
        if(imageToBeSaved==null){
            System.out.print("No image is being Edited !!\n");
            return;
        }
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("PNG Image", "*.png"),
            new FileChooser.ExtensionFilter("JPEG Image", "*.jpg")
        );
        File file = fileChooser.showSaveDialog(null);

        if(file != null){
            String name = file.getName().toLowerCase();

            if(name.endsWith(".png")){
                ImageIO.write(editor.getImage(), "png", file);
            }
            else if(name.endsWith(".jpg") || name.endsWith(".jpeg")){
                ImageIO.write(editor.getImage(), "jpg", file);
            }
        }
    }

    private void updateImageView(){
        BufferedImage bufferedImage = editor.getImage();
        Image fxImage = SwingFXUtils.toFXImage(bufferedImage, null);
        imageView.setImage(fxImage);
    }
}
