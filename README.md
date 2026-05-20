#### Planning Link

[Notion Kanban/Gantt](https://www.notion.so/3201f86dabd380e5b925e0ca1606c44b?v=3201f86dabd380569064000ceeee1896&source=copy_link)

# Team C - CTheLight
## Team Members
* Stefan Hall (Team Leader)
* Samuel Tyndall
* Seannah Nuttall
* Jack Searle
* Hunter Lynch

## ANDIE
When you run the ANDIE application, you will be first prompted to select your language preference between English and Maori. Another prompt will ask you to select either a dark or light theme for the graphical interface.

To open an image to edit within ANDIE, navigate to __File__ in the menu bar and select __Open__. Find the image you want to edit and once you have it selected, click __Open__ and the image will appear in the interface. Or, you can drag and drop the image directly into the __ANDIE__ interface.

From here you can edit your image using the features within the __Filter__, __Colour__, __Transform__ and __Draw__ menus. (see below for a description of the features) 
If you make a change to your image that you would like to reverse, navigate to the __Edit__ menu and select __Undo__ or press __ctrl+z__. You can reverse as many changes as you need. Selecting the __Redo__ option in the __Edit__ menu will add back the change that was reversed.

In the __View__ menu, you can select __Zoom In__ or __Zoom Out__ to change your view of the image without altering it. __Zoom Full__ will take you back to the original scale of the image.

When you are happy with your image, navigate to the __File__ menu. __Save__ will save your changes to the original file. __Save As__ will save your image as a separate _copy_ of the original. To export the image, select __Export As__ and select the file type you would like the image to be.


## New Features

#### Toolbar
Beneath the menu bar, there is now a __Toolbar__ which gives the user quick access to some of the common functions in __ANDIE__. The common functions included are opening a file, save the file, save as a copy, undo, redo, zoom in and zoom out.

#### Keyboard Shortcuts
__ANDIE__ now has keyboard shortcuts for common functions to  make editing faster. Below is a list of the shortcuts __ANDIE__ has.
| Function | Shortcut |
| ----------- | ----------- |
| Open | ctrl + O |
| Save | ctrl + S |
| Undo | ctrl + Z |
| Redo | ctrl + Y |
| Zoom In | ctrl + __+__ |
| Zoom Out | ctrl + __-__|
| Quit | ctrl + Q |

#### Drag and Drop

#### Filters
The __Sharpen Filter__ will enhance the difference between the neighbouring pixels. 

__Gaussian Blur__ and __Median Filter__ will both prompt you to enter a radius value between 1 and 10. This radius will affect how to filter is applied to the image.

The __Emboss Filter__ creates the effect of the image being pressed into or raised out of a sheet of paper. The drop down menu has eight different directions in which the filter could be applied.

__Sobel Edge Detection__ creates a similar result to the __Emboss Filter__. This filter can be applied horizontally(H), vertically(V) or a combination of the two (C).

__Random Scattering__ replaces each pixel in the output image with a random pixel from within some radius of the original pixel. You will be prompted to select a radius between 1 and 20 pixels.

The __Pixelation Filter__ gives the effect of reducing the resolution of the image. You will be prompted to enter a block size between 2 and 20 pixels and the average RGB value in ach block will be applied to the image.

#### Colour

__Image Inversion__ will invert the values of the three colour channels according to the calculation 255 minus the origianl value.

__Image Thresholding__ will prompt you to enter a threshold value between 0 and 255. Pixels with intensity values above the threshold will be changed to white, and below to black.

__Colour Channel Swapping__ will open another drop-down menu with the five different combinations of swapping the red, green and blue colour channels of the image.

Both __Brightness__ and __Contrast__ will prompt you to enter a percentage change between -100% and 100%. __Brightness__ will uniformly increase the brightness of the whole image while __Contrast__ will make the make the bright areas brighter and the dark areas darker.

A __Contrast Mask__ reduces the overall contrast in an image to make details in both very bright and very dark areas more visible. The drop down menu has four different blend formulas that apply subtle differences. Each formula will prompt you to enter a blur radius between 1 and 10 and a strength of the mask between 1 and 100.

#### Transform

__Resize__ will prompt the user to enter a scale factor between 0.05 and 10. Choosing a scale factor less than one will reduce the resolution of the image to match the scale. 

__Rotate__ has three different options in the __Transform__ menu. __Rotate 90° Left__, __Rotate 90° Right__ and __Rotate 180°__. These functions maintain the relation between the images pixels while changing its orientation.

__Flip__ has two options in the __Transform__ menu. __Flip Horizontally__ maintains the _y_ axis position of the pixels and inverts their _x_ value. Conversely, __Flip Vertically__ maintains the _x_ axis position of the pixels and inverts their _y_ value.

__Crop__ uses the mouse selection tool to select the part of the image that you want to keep.

#### Draw
The __Draw__ feature allows you to add graphics to your image. In the __Draw__ menu there are options to draw a __Line__, __Rectangle__ and __Ellipse__. For each option the mouse selection tool is used to get the dimensions of the object you would like to draw. A __Line__ is implemented from the top left to the bottom right corner of the mouse selection. Once the dimension is selected a colour menu will pop-up to allow you to select the colour you would like your graphic to be. Click __OK__ and your line will appear in the image. If you are drawing a __Rectangle__ or __Ellipse__ another menu will prompt you to select with the graphic is __Filled__ or __Outlined__.

#### Exporting
When a user decides to Export their final image, they are prompted with either ".Png" or ".Jpeg". This is the two file types a user can decide to export the finished image to. If there is any transparency in the image, saving to .Png raises no issues and exports normally. However, if a user decides to export to .Jpeg which doesnt support transparency - the image will first be "flattened" as in placed over a solid white background to remove any transparency.

### Testing
To test the functionality of the additional features, we used the provided test image which has the full colour spectrum, transperency and graphical elements. This helped us to observe whether the feature was working as intended or was making unexpected changes. Particularly, this was important for checking whether the alpha channel was correctly maintained after altering the image.



#### Bugs
* During __Save As__ the user can try and save the image as an unsupported file type. In this instance, only the ops file will be saved.

### JNI Error
If prompted with a JNI error or any other error trying to open the .jar file, This is caused by a wrong form of Java installed.
Please download Java 25 preferably before tyring to run the .jar file. To launch in CMD please use: "-jar andie-1.0.0.jar" in the /public folder. If running into errors again, please set your Java version to a working version in CMD like so: '"C:\...\Java25\java.exe" -jar andie-1.0.0.jar'

### Refactoring
During the writing of the Export function there was a few functions added to the EditableImage.java class, along side the functions that were already there like "Save" and "SaveAs". This handles flattening if nessacary, and saves the file to the desired file location and type.