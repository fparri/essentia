// SPDX-License-Identifier: Apache-2.0
package it.essentia.launcher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;

/** Apply orientation once to BitmapFactory output; owns the input if replaced. */
final class MediaOrientation {
    static Bitmap apply(Context c,Uri uri,Bitmap bitmap){
        if(bitmap==null)return null;
        try(java.io.InputStream in=c.getContentResolver().openInputStream(uri)){
            if(in==null)return bitmap;
            int orientation=new ExifInterface(in).getAttributeInt(ExifInterface.TAG_ORIENTATION,ExifInterface.ORIENTATION_NORMAL);
            float[] values=MediaRows.exifMatrix(orientation);
            if(values==null)return bitmap;
            Matrix matrix=new Matrix();matrix.setValues(values);
            Bitmap rotated=Bitmap.createBitmap(bitmap,0,0,bitmap.getWidth(),bitmap.getHeight(),matrix,true);
            if(rotated!=bitmap)bitmap.recycle();
            return rotated;
        }catch(Exception e){return bitmap;}
    }
}
