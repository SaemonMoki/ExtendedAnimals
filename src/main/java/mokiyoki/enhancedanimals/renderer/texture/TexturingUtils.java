package mokiyoki.enhancedanimals.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static com.mojang.blaze3d.platform.NativeImage.combine;
import static com.mojang.blaze3d.platform.NativeImage.getA;
import static com.mojang.blaze3d.platform.NativeImage.getB;
import static com.mojang.blaze3d.platform.NativeImage.getG;
import static com.mojang.blaze3d.platform.NativeImage.getR;

public class TexturingUtils {

    final static Logger LOGGER = LogManager.getLogger();
    private final static float COLOUR_DEGREE = 1F/255F;

    public static void createTexture(TextureLayer layer, String modLocation, ResourceManager manager, int x, int y) {
        layer.setTextureImage(loadNativeImage(layer.getTexture(), manager, modLocation, x, y));
    }

    public static NativeImage loadNativeImage(String texture, ResourceManager manager, String modLocation, int x, int y) {
        try {
            Resource iresource = manager.getResource(new ResourceLocation(modLocation+texture));
            NativeImage image = NativeImage.read(iresource.getInputStream());
            if (image.getWidth() != x || image.getHeight() != y) {
                NativeImage image1 = new NativeImage(x, y, true);
                int xb = image.getWidth();
                int yb = image.getHeight();
                if (xb >= x && yb >= y) {
                    int scale = (int)(((float) xb)/((float) x));
                    int scaleSize = scale*scale;
                    for (int i = 0; i < y; i++) {
                        for (int j = 0; j < x;j++) {
                            float r = 0.0F;
                            float g = 0.0F;
                            float b = 0.0F;
                            float a = 0.0F;
                            float f = 1F/255F;
                            for (int k = 0; k < scale; k++) {
                                for (int l = 0; l < scale; l++) {
                                    int getX = (j*scale)+l;
                                    int getY = (i*scale)+k;
                                    int color = image.getPixelRGBA(getX, getY);
                                    float val = getR(color)*f;
                                    r += val*val;
                                    val = (float)getG(color)*f;
                                    g += val*val;
                                    val = (float)getB(color)*f;
                                    b += val*val;
                                    val = (float)getA(color)*f;
                                    a += val*val;
                                }
                            }
                            image1.setPixelRGBA(j, i, combine( ((int)(255*(Math.sqrt(a/scaleSize)))), ((int)(255*(Math.sqrt(b/scaleSize)))), ((int)(255*(Math.sqrt(g/scaleSize)))), ((int)(255*(Math.sqrt(r/scaleSize))))));
                        }
                    }

                } else if (xb <= x && yb <=y) {
                    int scale = (int)(((float) x)/((float) xb));
                    for (int i = 0; i < yb; i++) {
                        for (int j = 0; j < xb; j++) {
                            image1.fillRect(j*scale, i*scale, scale, scale, image.getPixelRGBA(j, i));
                        }
                    }
                }
                image = image1;
            }
            return image;
        } catch (Exception e) {
            throw new IllegalStateException("Couldn't load layered image", e);
        }
    }

    public static NativeImage applyRGBBlend(NativeImage textureImage, int rgb) {
        for(int i = 0; i < textureImage.getHeight(); ++i) {
            for (int j = 0; j < textureImage.getWidth(); ++j) {
                blendRGB(j, i, rgb, textureImage);
            }
        }
        return textureImage;
    }

    public static NativeImage applySetRGB(NativeImage textureImage, int rgb) {
        for(int i = 0; i < textureImage.getHeight(); ++i) {
            for (int j = 0; j < textureImage.getWidth(); ++j) {
                setRGB(j, i, rgb, textureImage);
            }
        }
        return textureImage;
    }

    public static NativeImage applyShadeMelanin(NativeImage textureImage, int rgb) {
        for(int i = 0; i < textureImage.getHeight(); ++i) {
            for (int j = 0; j < textureImage.getWidth(); ++j) {
                shadeMelanin(j, i, rgb, textureImage);
            }
        }
        return textureImage;
    }

    public static NativeImage applyBGRBlend(NativeImage textureImage, int rgb) {
        for(int i = 0; i < textureImage.getHeight(); ++i) {
            for (int j = 0; j < textureImage.getWidth(); ++j) {
                blendBGR(j, i, rgb, textureImage);
            }
        }
        return textureImage;
    }

    public static NativeImage applyBGRABlend(NativeImage textureImage, int rgba) {
        for(int i = 0; i < textureImage.getHeight(); ++i) {
            for (int j = 0; j < textureImage.getWidth(); ++j) {
                blendBGRA(j, i, rgba, textureImage);
            }
        }
        return textureImage;
    }

    public static NativeImage applyHueShift(NativeImage textureImage, int ahsb) {
//        if (ahsb!=0) {
            for(int i = 0; i < textureImage.getHeight(); ++i) {
                for (int j = 0; j < textureImage.getWidth(); ++j) {
                    blendAH(j, i, ahsb, textureImage);
                }
            }
//        }
        return textureImage;
    }

    public static NativeImage applyPheomelanin(NativeImage image, List<NativeImage> groupImages) {
        for(int i = 0; i < image.getHeight(); ++i) {
            for (int j = 0; j < image.getWidth(); ++j) {
//                blendPheomelanin(j, i, image);
                stackPheomelanin(j, i, image, retrieveColColours(groupImages, j, i));
            }
        }
        return image;
    }

    public static void applyPixelLayer(NativeImage baseImage, NativeImage appliedImage) {
        for(int i = 0; i < appliedImage.getHeight(); ++i) {
            for(int j = 0; j < appliedImage.getWidth(); ++j) {
                layerPixel(baseImage, j, i, appliedImage.getPixelRGBA(j, i));
            }
        }
    }

    public static void applyClippedPixelLayer(NativeImage baseImage, NativeImage appliedImage) {
        for(int i = 0; i < appliedImage.getHeight(); ++i) {
            for(int j = 0; j < appliedImage.getWidth(); ++j) {
                clipPixel(baseImage, j, i, appliedImage.getPixelRGBA(j, i));
            }
        }
    }

    public static void multiplyPixelLayer(NativeImage baseImage, NativeImage appliedImage) {
        for(int i = 0; i < appliedImage.getHeight(); ++i) {
            for(int j = 0; j < appliedImage.getWidth(); ++j) {
                blendRGB(j, i, appliedImage.getPixelRGBA(j, i), baseImage);
            }
        }
    }

    public static void applyAlphaMaskBlend(NativeImage maskingImage, NativeImage appliedImage) {
        for (int i = 0; i < appliedImage.getHeight(); ++i) {
            for (int j = 0; j < appliedImage.getWidth(); ++j) {
                maskAlpha(j, i, maskingImage, appliedImage);
            }
        }
    }

    public static void applyAverageBlend(NativeImage baseImage, List<NativeImage> appliedImages) {
        for(int i = 0; i < baseImage.getHeight(); ++i) {
            for(int j = 0; j < baseImage.getWidth(); ++j) {
                averageAlpha(baseImage, j, i, retrieveColColours(appliedImages, j, i));
            }
        }
    }

    private static List<Integer> retrieveColColours(List<NativeImage> appliedImages, int j, int i) {
        List<Integer> colColours = new ArrayList<>();

        for (NativeImage appliedImage: appliedImages) {
            colColours.add(appliedImage.getPixelRGBA(j, i));
        }

        return colColours;
    }

    public static NativeImage mirrorTexture(NativeImage image, int[] cubes) {
        if (cubes.length > 1) {
            int l = cubes.length;

            for (int i = 0; i < l; i+=6) {
                switch (cubes[i]) {
                    default -> {
                        // mirror cube across the x axis
                        // t = type
                        // t u v size:x size:y size:z
                        mirrorCube(image, cubes[i+1], cubes[i+2], cubes[i+3], cubes[i+4], cubes[i+5]);
                    }
                    case 1 -> {
                        // mirror cube with another cube
                        // t u1 v1 u2 v2 size:x size:y size:z
                        mirrorCubes(image, cubes[i+1], cubes[i+2], cubes[i+3], cubes[i+4], cubes[i+5], cubes[i+6], cubes[i+7]);

                        i+=2; // add two to bump index to next cube instruction
                    }
                    case 2 -> {
                        // swap transposed cubes
                        swapCubes(image, cubes[i+1], cubes[i+2], cubes[i+3], cubes[i+4], cubes[i+5], cubes[i+6], cubes[i+7]);
                        i+=2;
                    }
                }
            }

        }

        return image;
    }

    private static void swapCubes(NativeImage image, int u1, int v1, int u2, int v2, int x, int y, int z) {
        swapSquares(image, u1, v1, u2, v2,0, z, x + (2*z), y);
        swapSquares(image, u1, v1, u2, v2, z,0, x, z);
        swapSquares(image, u1, v1, u2, v2,z+x, 0, x, z);
        swapSquares(image, u1, v1, u2, v2,x+(2*z), z, x, y);
    }

    private static void swapSquares(NativeImage image, int u1, int v1, int u2, int v2, int uOffset, int vOffset, int x, int y) {
        u1 += uOffset;
        u2 += uOffset;
        v1 += vOffset;
        v2 += vOffset;

        for (int i = 0; i < x; i++) {
            for (int j = 0; j < y; j++) {
                swapPixels(image, u1 + i, v1 + j, u2 + i, v2 + j);
            }
        }
    }

    private static void mirrorCubes(NativeImage image, int u1, int v1, int u2, int v2, int x, int y, int z) {
        mirrorSquares(image, u1, v1, u2, v2,0, z, x + (2*z), y);
        mirrorSquares(image, u1, v1, u2, v2, z,0, x, z);
        mirrorSquares(image, u1, v1, u2, v2,z+x, 0, x, z);
        mirrorSquares(image, u1, v1, u2, v2,x+(2*z), z, x, y);
    }

    private static void mirrorSquares(NativeImage image, int u1, int v1, int u2, int v2, int uOffset, int vOffset, int x, int y) {
        u1 += uOffset;
        u2 += uOffset;
        v1 += vOffset;
        v2 += vOffset;

        for (int i = 0; i < x; i++) {
            for (int j = 0; j < y; j++) {
                swapPixels(image, u1 + i, v1 + j, u2 + ((x-1)-i), v2+j);
            }
        }
    }

    private static void mirrorCube(NativeImage image, int u, int v, int x, int y, int z) {
        mirrorSquare(image, u, v + z, x + (2*z), y);
        mirrorSquare(image, u+z, v, x, z);
        mirrorSquare(image, u+z+x, v, x, z);
        mirrorSquare(image, u+x+(2*z), v + z, x, y);
    }

    private static void mirrorSquare(NativeImage image, int x1, int y1, int x2, int y2) {
        x2 += x1 - 1;
        y2 += y1;

        while (x1 < x2) {
            for (int j = y1; j < y2; j++) {
                swapPixels(image, x1, j, x2, j);
            }
            x1 += 1;
            x2 -= 1;
        }
    }

    private static void swapPixels(NativeImage image, int x1, int y1, int x2, int y2) {
        int colour1 = image.getPixelRGBA(x1, y1);
        int colour2 = image.getPixelRGBA(x2, y2);
        image.setPixelRGBA(x1, y1, colour2);
        image.setPixelRGBA(x2, y2, colour1);
    }

    //Layers the base image's and supplied image's pixels together
    private static void layerPixel(NativeImage baseImage, int xIn, int yIn, int colIn) {
        int i = baseImage.getPixelRGBA(xIn, yIn);
        float layerA = (float)getA(colIn) * COLOUR_DEGREE;
        float layerB = (float)getB(colIn) * COLOUR_DEGREE;
        float layerG = (float)getG(colIn) * COLOUR_DEGREE;
        float layerR = (float)getR(colIn) * COLOUR_DEGREE;
        float baseA = (float)getA(i) * COLOUR_DEGREE;
        float baseB = (float)getB(i) * COLOUR_DEGREE;
        float baseG = (float)getG(i) * COLOUR_DEGREE;
        float baseR = (float)getR(i) * COLOUR_DEGREE;
        float inverseBaseA = 1.0F - baseA;
        float inverseLayerA = 1.0F - layerA;
        float outAlpha = cleanValue(baseA+(inverseBaseA * layerA));
        float outBlue = cleanValue(((layerB * layerA) + (inverseLayerA * (baseB*baseA)))/outAlpha);
        float outGreen = cleanValue(((layerG * layerA) + (inverseLayerA * (baseG*baseA)))/outAlpha);
        float outRed = cleanValue(((layerR * layerA) + (inverseLayerA * (baseR*baseA)))/outAlpha);

        int j = (int)(outAlpha * 255.0F);
        int k = (int)(outBlue * 255.0F);
        int l = (int)(outGreen * 255.0F);
        int i1 = (int)(outRed * 255.0F);
        baseImage.setPixelRGBA(xIn, yIn, combine(j, k, l, i1));
    }

    private static void clipPixel(NativeImage baseImage, int xIn, int yIn, int colIn) {
        int i = baseImage.getPixelRGBA(xIn, yIn);
        int baseA = getA(i);
        if (baseA == 0) {
            return;
        }
        float layerA = (float)getA(colIn) * COLOUR_DEGREE;
        float inverseLayerA = 1.0F - layerA;
        int outB = (int)(getB(colIn) * layerA + getB(i) * inverseLayerA);
        int outG = (int)(getG(colIn) * layerA + getG(i) * inverseLayerA);
        int outR = (int)(getR(colIn) * layerA + getR(i) * inverseLayerA);
        baseImage.setPixelRGBA(xIn, yIn, combine(baseA, outB, outG, outR));
    }

    private static void maskAlpha(int xIn, int yIn, NativeImage maskingImage, NativeImage nativeImage) {
        int i = nativeImage.getPixelRGBA(xIn, yIn);
        int maskRGBA = maskingImage.getPixelRGBA(xIn, yIn);

        float originalAlpha = ((float)(i >> 24 & 255))/255F;
        float maskingAlpha = ((float)(maskRGBA >> 24 & 255))/255F;

        int j = (int)(maskingAlpha * originalAlpha * 255F);

        maskingImage.setPixelRGBA(xIn, yIn, j << 24 | (i >> 16 & 255) << 16 | (i >> 8 & 255) << 8 | (i & 255));
    }

    protected static void cutoutAlpha(int xIn, int yIn, NativeImage maskingImage, NativeImage nativeImage) {
        int maskA = maskingImage.getPixelRGBA(xIn, yIn) >> 24 & 255;
        if (maskA != 255) {
            int colour = nativeImage.getPixelRGBA(xIn, yIn);
            maskA = 255-maskA;
            float a = ((float)maskA)/255F;
            a = a * ((colour >> 24 & 255)/255F);
            maskA = (int)(a * 255F);

            maskingImage.setPixelRGBA(xIn, yIn, maskA << 24 | (colour >> 16 & 255) << 16 | (colour >> 8 & 255) << 8 | (colour & 255));
        } else {
            maskingImage.setPixelRGBA(xIn, yIn, 0);
        }
    }

    private static void averageAlpha(NativeImage baseImage, int xIn, int yIn, List<Integer> colIns) {
        int i = baseImage.getPixelRGBA(xIn, yIn);

        float size = 1.0F / (colIns.size()+1.0F);
        float alpha = getA(i) * size * COLOUR_DEGREE;
        float red = getR(i) * alpha;
        float green = getG(i) * alpha;
        float blue = getB(i) * alpha;

        for (Integer layerColor : colIns) {
            float layerAlpha = getA(layerColor) * size * COLOUR_DEGREE;
            alpha += layerAlpha;
            red += getR(layerColor) * layerAlpha;
            green += getG(layerColor) * layerAlpha;
            blue += getB(layerColor) * layerAlpha;
        }

        baseImage.setPixelRGBA(xIn, yIn, combine((int)(cleanColourValue(alpha*255.0F)), (int)cleanColourValue(blue), (int)cleanColourValue(green), (int)cleanColourValue(red)));
    }

    //Blends the supplied image with a specified bgr
    private static void blendBGR(int xIn, int yIn, int rgbDye, NativeImage nativeimage) {
        int i = nativeimage.getPixelRGBA(xIn, yIn);

        float originalAlpha = (float)(i >> 24 & 255) * COLOUR_DEGREE;

        if(originalAlpha != 0.0) {
            float r = (float)(rgbDye >> 16 & 255) * COLOUR_DEGREE;
            float g = (float)(rgbDye >> 8 & 255) * COLOUR_DEGREE;
            float b = (float)(rgbDye >> 0 & 255) * COLOUR_DEGREE;
            float originalBlue = (float)(i >> 16 & 255) * COLOUR_DEGREE;
            float originalGreen = (float)(i >> 8 & 255) * COLOUR_DEGREE;
            float originalRed = (float)(i >> 0 & 255) * COLOUR_DEGREE;

            float f10 = b * 255 * originalBlue;
            float f11 = g * 255 * originalGreen;
            float f12 = r * 255 * originalRed;

            int j = (int)(originalAlpha * 255.0F);
            int k = (int)(f10);
            int l = (int)(f11);
            int i1 = (int)(f12);

            nativeimage.setPixelRGBA(xIn, yIn, j << 24 | k << 16 | l << 8 | i1 << 0);
        }
    }

    private static void blendBGRA(int xIn, int yIn, int rgba, NativeImage nativeimage) {
        int i = nativeimage.getPixelRGBA(xIn, yIn);

        float originalAlpha = (float)(i >> 24 & 255) * COLOUR_DEGREE;

        if(originalAlpha != 0.0F) {
            float a = (float)(rgba >> 24 & 255) * COLOUR_DEGREE;
            if (a != 0.0F) {
                float r = (float) (rgba >> 16 & 255) * COLOUR_DEGREE;
                float g = (float) (rgba >> 8 & 255) * COLOUR_DEGREE;
                float b = (float) (rgba >> 0 & 255) * COLOUR_DEGREE;
                float originalBlue = (float) (i >> 16 & 255) * COLOUR_DEGREE;
                float originalGreen = (float) (i >> 8 & 255) * COLOUR_DEGREE;
                float originalRed = (float) (i >> 0 & 255) * COLOUR_DEGREE;

                float f10 = b * 255 * originalBlue;
                float f11 = g * 255 * originalGreen;
                float f12 = r * 255 * originalRed;

                int j = (int) (originalAlpha * a * 255);
                int k = (int) (f10);
                int l = (int) (f11);
                int i1 = (int) (f12);

                nativeimage.setPixelRGBA(xIn, yIn, j << 24 | k << 16 | l << 8 | i1 << 0);
            } else {
                nativeimage.setPixelRGBA(xIn, yIn, 0);
            }
        }
    }

    //Blends the supplied image with a specified rbg
    private static void blendRGB(int xIn, int yIn, int rgbDye, NativeImage nativeimage) {
        int i = nativeimage.getPixelRGBA(xIn, yIn);

        float originalAlpha = (float)(i >> 24 & 255) * COLOUR_DEGREE;

        if(originalAlpha != 0.0) {
            float f1 = (float)(rgbDye >> 16 & 255) * COLOUR_DEGREE;
            float f2 = (float)(rgbDye >> 8 & 255) * COLOUR_DEGREE;
            float f3 = (float)(rgbDye >> 0 & 255) * COLOUR_DEGREE;
            float r = (float)(i >> 16 & 255) * COLOUR_DEGREE;
            float f6 = (float)(i >> 8 & 255) * COLOUR_DEGREE;
            float f7 = (float)(i >> 0 & 255) * COLOUR_DEGREE;

            float f10 = f1 * 255 * r;
            float f11 = f2 * 255 * f6;
            float f12 = f3 * 255 * f7;

            int j = (int)(originalAlpha * 255.0F);
            int k = (int)(f10);
            int l = (int)(f11);
            int i1 = (int)(f12);

            nativeimage.setPixelRGBA(xIn, yIn, j << 24 | k << 16 | l << 8 | i1 << 0);
        }
    }

    //Blends the supplied image with a specified rbg
    private static void setRGB(int xIn, int yIn, int rgbDye, NativeImage nativeimage) {
        int i = nativeimage.getPixelRGBA(xIn, yIn);

        int originalAlpha = i >> 24 & 255;

        if(originalAlpha != 0) {
//            float oa = originalAlpha * COLOUR_DEGREE;
//            float da = (float)(rgbDye >> 24 & 255) * COLOUR_DEGREE;
//            originalAlpha = (int)(oa * da * 255F);
            int r = (rgbDye >> 16 & 255);
            int g = (rgbDye >> 8 & 255);
            int b = (rgbDye >> 0 & 255);

            nativeimage.setPixelRGBA(xIn, yIn, originalAlpha << 24 | r << 16 | g << 8 | b);
        }
    }

    private static void blendAH(int x, int y, int ah, NativeImage nativeimage) {
        int i = nativeimage.getPixelRGBA(x, y);

        int a = 255 - (ah >> 8 & 255);
        if (a!=0) {
            if (a!=255) {
                a = (int)(((float)a*COLOUR_DEGREE)*((float)(i >> 24 & 255) * COLOUR_DEGREE)*255F);
                int h = ah & 255;

                int r = i >> 16 & 255;
                int g = i >> 8 & 255;
                int b = i & 255;

                if (h!=0) {
                    float hue, saturation, brightness;
                    int cmax = Math.max(r, g);
                    if (b > cmax) cmax = b;
                    int cmin = Math.min(r, g);
                    if (b < cmin) cmin = b;

                    brightness = ((float) cmax) / 255.0f;

                    if (cmax != 0) {
                        saturation = ((float) (cmax - cmin)) / ((float) cmax);
                    } else {
                        saturation = 0;
                    }
                    if (saturation == 0) {
                        hue = 0;
                    } else {
                        float redc = ((float) (cmax - r)) / ((float) (cmax - cmin));
                        float greenc = ((float) (cmax - g)) / ((float) (cmax - cmin));
                        float bluec = ((float) (cmax - b)) / ((float) (cmax - cmin));
                        if (r == cmax) {
                            hue = bluec - greenc;
                        } else if (g == cmax) {
                            hue = 2.0f + redc - bluec;
                        } else {
                            hue = 4.0f + greenc - redc;
                            hue = hue / 6.0f;
                            if (hue < 0) {
                                hue = hue + 1.0f;
                            }
                        }
                    }
                    hue += ((float) h) * COLOUR_DEGREE;
                    hue = hue > 1.0F ? hue-1.0F : hue;

                    if (saturation == 0) {
                        r = g = b = (int) (brightness * 255.0f + 0.5f);
                    } else {
                        float hueConversionVal = (hue - (float)Math.floor(hue)) * 6.0f;
                        float f = hueConversionVal - (float)java.lang.Math.floor(hueConversionVal);
                        float p = brightness * (1.0f - saturation);
                        float q = brightness * (1.0f - saturation * f);
                        float t = brightness * (1.0f - (saturation * (1.0f - f)));
                        switch ((int) hueConversionVal) {
                            case 0:
                                r = (int) (brightness * 255.0f + 0.5f);
                                g = (int) (t * 255.0f + 0.5f);
                                b = (int) (p * 255.0f + 0.5f);
                                break;
                            case 1:
                                r = (int) (q * 255.0f + 0.5f);
                                g = (int) (brightness * 255.0f + 0.5f);
                                b = (int) (p * 255.0f + 0.5f);
                                break;
                            case 2:
                                r = (int) (p * 255.0f + 0.5f);
                                g = (int) (brightness * 255.0f + 0.5f);
                                b = (int) (t * 255.0f + 0.5f);
                                break;
                            case 3:
                                r = (int) (p * 255.0f + 0.5f);
                                g = (int) (q * 255.0f + 0.5f);
                                b = (int) (brightness * 255.0f + 0.5f);
                                break;
                            case 4:
                                r = (int) (t * 255.0f + 0.5f);
                                g = (int) (p * 255.0f + 0.5f);
                                b = (int) (brightness * 255.0f + 0.5f);
                                break;
                            case 5:
                                r = (int) (brightness * 255.0f + 0.5f);
                                g = (int) (p * 255.0f + 0.5f);
                                b = (int) (q * 255.0f + 0.5f);
                                break;
                        }
                    }
                }

                nativeimage.setPixelRGBA(x, y, a << 24 | r << 16 | g << 8 | b);
            }
        } else {
            nativeimage.setPixelRGBA(x, y, 0);
        }
    }

    private static void stackPheomelanin(int x, int y, NativeImage image, List<Integer> rgbStack) {
        float[] colour = blendPheomelanin(x, y, image);

        for (Integer c : rgbStack) {
            float[] i = new float[] {0.0F, 0.0F, 0.0F, (float)(c >> 24 & 255) * COLOUR_DEGREE};
            if (i[3] != 0.0F) {
                Color.RGBtoHSB(c & 255, c >> 8 & 255, c >> 16 & 255, i);
                i[0] += (0.1666F-i[0]) * (1.0F-i[3]);
                float mod = i[3]*(i[1]);
                colour[0] = colour[0] == 0.0F? i[0] : (colour[0]*(1.0F-mod)) + (i[0]*mod);
                colour[1] = (colour[1]*(1.0F-i[3])) + (i[1]*i[3]);
                colour[2] = (colour[2] + i[2])*0.5F;
                colour[3] += (1.0F-colour[3])*i[3];
            }
        }

        int rgb = Color.HSBtoRGB(Math.max(colour[0], 0.0F), colour[1], colour[2]);
        int r = rgb >> 16 & 255;
        int g = rgb >> 8 & 255;
        int b = rgb & 255;

        image.setPixelRGBA(x, y, (int)(colour[3]*255) << 24 | b << 16 | g << 8 | r);

    }

    private static float[] blendPheomelanin(int x, int y, NativeImage image) {
        int i = image.getPixelRGBA(x, y);

        float alpha = (float)(i >> 24 & 255) * COLOUR_DEGREE;

        if(alpha != 0.0) {
            float[] colour = Color.RGBtoHSB(i & 255, i >> 8 & 255, i >> 16 & 255, null);

            colour[0] += (0.1666F-colour[0])*(1.0F-alpha);
//            colour[1] += (1.0F-colour[1])*0.5F*(1.0F-(alpha));
            colour[2] += (1.0F-colour[2])*(1.0F-(alpha));

            return new float[] {colour[0], colour[1], colour[2], alpha};
        }

        return new float[] {0.1666F, 0.5F, 0.5F, 0.0F};
    }

    private static void shadeFeather(NativeImage baseImage) {
        int x = baseImage.getWidth();
        int y = baseImage.getHeight();
        int x2 = 0;
        int y2 = 0;
        for (int i=0;i < baseImage.getWidth(); i++) {
            for (int j = 0; j < baseImage.getHeight(); j++) {
                if (baseImage.getPixelRGBA(i, j) != 0) {
                    if (x > i) x = i;
                    if (y < j) y = j;
                    if (x2 < i) x2 = i;
                    if (y2 < j) y2 = j;
                }
            }
        }

        // arc_width = distance between start and end point of the feather
        // arc_height = arc_width ??? arc_height
        // radius = (arc_height/2) + (pow(arc_width,2)/(8*arc_height))
        // ??? profit

    }

    protected static int[][] getFeatherColour(NativeImage baseImage) {
        int[][] featherColour = new int[128][25];
        for (int y = 0; y < 25; y++) {
            for (int x = 0; x < 128; x++) {
                featherColour[x][y] = baseImage.getPixelRGBA(92+x, 170+y);
                baseImage.setPixelRGBA(92+x, 170+y, 0);
            }
        }
        return featherColour;
    }

    protected static void processFeathers(NativeImage baseImage, NativeImage feathers, int[][] map, int[][] featherColour) {
        int h = baseImage.getHeight();
        int w = baseImage.getWidth();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int colour = feathers.getPixelRGBA(x, y);
                if (colour!=0) {
                    int blue = colour >> 16 & 255;
                    int green = Math.min(Math.round((colour >> 8 & 255) * 0.5F), 127);
                    int red = colour & 255;
                    colour = 0;
                    if (red > 0) {
                        colour = featherColour[green][0];
                    } else {
                        for (int map_y = 0; map_y < 25; map_y++) {
                            int value = map[green][map_y] >> 16 & 255;
                            int nextValue = map_y == 24?0:(map[green][map_y+1] >> 16 & 255);
                            if (blue == value || nextValue == 0) {
                                colour = featherColour[green][map_y];
                            } else if (blue > value && blue < nextValue) {
                                colour = featherColour[green][map_y];
                            }
                            if (colour!=0) {
                                break;
                            }
                        }
                    }
                    if (colour!=0) {
                        baseImage.setPixelRGBA(x, y, colour);
                    }
                }
            }
        }
    }

    public static void shadeMelanin(int xIn, int yIn, int rgbaDye, NativeImage nativeimage) {
        int i = nativeimage.getPixelRGBA(xIn, yIn);

        float layerAlpha = 1.0F - ((float)(rgbaDye >> 24 & 255) / 255.0F);
        float layerBlue = (float)(rgbaDye >> 16 & 255) / 255.0F;
        float layerGreen = (float)(rgbaDye >> 8 & 255) / 255.0F;
        float layerRed = (float)(rgbaDye >> 0 & 255) / 255.0F;
        float originalAlpha = (float)(i >> 24 & 255) / 255.0F;

        if (originalAlpha != 0.0F) {

            if (layerAlpha == originalAlpha) {
                originalAlpha = 0.5F;
            } else if (layerAlpha > originalAlpha) {
                originalAlpha = (originalAlpha*0.5F)/layerAlpha;
            } else {
                originalAlpha = 1.0F - (((1.0F-originalAlpha)*0.5F)/(1.0F-layerAlpha));
            }

            originalAlpha = originalAlpha > 1.0F ? 1.0F : originalAlpha;
            originalAlpha = originalAlpha < 0.0F ? 0.0F : originalAlpha;

            int j = (int) (originalAlpha * 255.0F);
            int k = (int)(layerBlue * 255.0F);
            int l = (int)(layerGreen * 255.0F);
            int i1 = (int)(layerRed * 255.0F);

            nativeimage.setPixelRGBA(xIn, yIn, j << 24 | k << 16 | l << 8 | i1 << 0);
        }
    }

    private static float cleanValue(float value) {
        if (value > 1.0F) {
            return 1.0F;
        }
        return value;
    }

    private static float cleanColourValue(float value) {
        if (value > 255.0F) {
            return 255.0F;
        }
        return Math.max(value, 0.0F);
    }

}
