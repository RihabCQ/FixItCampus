package com.fixitcampus;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Simple helper methods for status/priority badge styling and local image handling.
 */
public class UiHelper {

    /**
     * Applies the appropriate text color and soft rounded background to a status badge TextView.
     */
    public static void styleStatusBadge(Context context, TextView badge, String status) {
        int textColor;
        int bgColor;

        if ("NOUVEAU".equals(status)) {
            textColor = ContextCompat.getColor(context, R.color.status_nouveau);
            bgColor = ContextCompat.getColor(context, R.color.status_nouveau_bg);
        } else if ("AFFECTÉ".equals(status)) {
            textColor = ContextCompat.getColor(context, R.color.status_affecte);
            bgColor = ContextCompat.getColor(context, R.color.status_affecte_bg);
        } else if ("EN_COURS".equals(status)) {
            textColor = ContextCompat.getColor(context, R.color.status_en_cours);
            bgColor = ContextCompat.getColor(context, R.color.status_en_cours_bg);
        } else if ("RÉSOLU".equals(status)) {
            textColor = ContextCompat.getColor(context, R.color.status_resolu);
            bgColor = ContextCompat.getColor(context, R.color.status_resolu_bg);
        } else if ("CLÔTURÉ".equals(status)) {
            textColor = ContextCompat.getColor(context, R.color.status_cloture);
            bgColor = ContextCompat.getColor(context, R.color.status_cloture_bg);
        } else if ("REJETÉ".equals(status)) {
            textColor = ContextCompat.getColor(context, R.color.status_rejete);
            bgColor = ContextCompat.getColor(context, R.color.status_rejete_bg);
        } else if ("ROUVERT".equals(status)) {
            textColor = ContextCompat.getColor(context, R.color.status_rouvert);
            bgColor = ContextCompat.getColor(context, R.color.status_rouvert_bg);
        } else {
            textColor = ContextCompat.getColor(context, R.color.text_secondary);
            bgColor = ContextCompat.getColor(context, R.color.border_color);
        }

        badge.setText(status);
        badge.setTextColor(textColor);

        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(50f);
        drawable.setColor(bgColor);
        badge.setBackground(drawable);
    }

    /**
     * Shows or styles the urgent red indicator if priority is URGENTE.
     */
    public static void stylePriorityIndicator(Context context, TextView priorityBadge, String priority) {
        if ("URGENTE".equals(priority)) {
            priorityBadge.setVisibility(View.VISIBLE);
            priorityBadge.setText("URGENTE");
            priorityBadge.setTextColor(ContextCompat.getColor(context, R.color.priority_urgente));
            GradientDrawable drawable = new GradientDrawable();
            drawable.setCornerRadius(50f);
            drawable.setColor(ContextCompat.getColor(context, R.color.priority_urgente_bg));
            priorityBadge.setBackground(drawable);
        } else if (priority != null && !priority.isEmpty()) {
            priorityBadge.setVisibility(View.VISIBLE);
            priorityBadge.setText(priority);
            int color = ContextCompat.getColor(context, R.color.text_secondary);
            if ("HAUTE".equals(priority)) {
                color = ContextCompat.getColor(context, R.color.priority_haute);
            } else if ("MOYENNE".equals(priority)) {
                color = ContextCompat.getColor(context, R.color.priority_moyenne);
            }
            priorityBadge.setTextColor(color);
            GradientDrawable drawable = new GradientDrawable();
            drawable.setCornerRadius(50f);
            drawable.setColor(ContextCompat.getColor(context, R.color.background_light));
            priorityBadge.setBackground(drawable);
        } else {
            priorityBadge.setVisibility(View.GONE);
        }
    }

    /**
     * Loads an image from a local file path safely, falling back to a placeholder icon.
     */
    public static void loadReportImage(ImageView imageView, String path) {
        if (path != null && !path.isEmpty()) {
            File file = new File(path);
            if (file.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(path);
                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap);
                    imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                    return;
                }
            }
        }
        imageView.setImageResource(R.drawable.ic_image_placeholder);
        imageView.setScaleType(ImageView.ScaleType.CENTER);
    }

    /**
     * Copies and compresses an image selected from gallery/camera into app internal storage.
     */
    public static String saveCompressedImage(Context context, Uri imageUri) {
        try {
            InputStream input = context.getContentResolver().openInputStream(imageUri);
            if (input == null) return "";
            Bitmap original = BitmapFactory.decodeStream(input);
            input.close();
            if (original == null) return "";

            int maxDim = 1024;
            int width = original.getWidth();
            int height = original.getHeight();
            if (width > maxDim || height > maxDim) {
                float ratio = Math.min((float) maxDim / width, (float) maxDim / height);
                original = Bitmap.createScaledBitmap(original, Math.round(width * ratio), Math.round(height * ratio), true);
            }

            File dir = new File(context.getFilesDir(), "images");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File outFile = new File(dir, "img_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream out = new FileOutputStream(outFile);
            original.compress(Bitmap.CompressFormat.JPEG, 80, out);
            out.flush();
            out.close();
            return outFile.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }
}
