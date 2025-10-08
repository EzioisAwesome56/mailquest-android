package com.alysoft.dankengine.backends.android;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.graphics.*;
import android.graphics.drawable.BitmapDrawable;
import android.os.Build;
import android.os.Environment;
import android.text.InputType;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import androidx.core.app.ActivityCompat;
import com.alysoft.dankengine.backends.base.EngineBackend;
import com.alysoft.dankengine.renderer.DankColor;
import com.alysoft.dankengine.renderer.DankFont;
import com.alysoft.dankengine.renderer.DankGraphic;
import com.alysoft.dankengine.utility.DankButtons;
import com.alysoft.dankengine.utility.MousePos;
import com.alysoft.mailquestandroid.databinding.FragmentGameBinding;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.SystemUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;

import java.awt.font.TextAttribute;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.AttributedCharacterIterator;
import java.text.AttributedString;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Hashtable;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class AndroidBackend extends EngineBackend {
    private Activity act;
    private Context ctx;
    private ImageView gameView;
    private String name;
    private Bitmap frame;
    private Canvas canvas;
    private FragmentGameBinding view_binding;

    public AndroidBackend(String[] args, Activity act, Context ctx, ImageView view, String name, FragmentGameBinding binding){
        // create new object
        this.act = act;
        this.ctx = ctx;
        this.gameView = view;
        this.name = name;
        this.view_binding = binding;
        // do some other init crap
        this.setupInputs();
    }
    @Override
    public boolean writeTextFile(String filename, String content) {
        throw new RuntimeException("STUB");
    }

    private boolean input_up = false;
    private boolean input_down = false;
    private boolean input_left = false;
    private boolean input_right = false;
    private boolean input_action = false;
    private boolean input_cancel = false;
    private boolean input_start = false;

    /**
     * attaches listeners to all the inputs on the UI
     */
    private void setupInputs(){
        this.view_binding.inputUp.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()){
                    case MotionEvent.ACTION_DOWN:
                        input_up = true;
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        input_up = false;
                        break;
                }
                return true;
            }
        });
        this.view_binding.inputDown.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()){
                    case MotionEvent.ACTION_DOWN:
                        input_down = true;
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        input_down = false;
                        break;
                }
                return true;
            }
        });
        this.view_binding.inputLeft.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()){
                    case MotionEvent.ACTION_DOWN:
                        input_left = true;
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        input_left = false;
                        break;
                }
                return true;
            }
        });
        this.view_binding.inputRight.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()){
                    case MotionEvent.ACTION_DOWN:
                        input_right = true;
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        input_right = false;
                        break;
                }
                return true;
            }
        });
        this.view_binding.inputAction.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()){
                    case MotionEvent.ACTION_DOWN:
                        input_action = true;
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        input_action = false;
                        break;
                }
                return true;
            }
        });
        this.view_binding.inputCancel.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()){
                    case MotionEvent.ACTION_DOWN:
                        input_cancel = true;
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        input_cancel = false;
                        break;
                }
                return true;
            }
        });
        this.view_binding.inputStart.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()){
                    case MotionEvent.ACTION_DOWN:
                        input_start = true;
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        input_start = false;
                        break;
                }
                return true;
            }
        });
    }

    @Override
    public boolean writeFile(String filename, byte[] content) {
        throw new RuntimeException("STUB");
    }

    @Override
    public String readTextFile(String filename) throws IOException {
        throw new RuntimeException("STUB");
    }

    @Override
    public boolean writeCrashLog(String content) {
        // get a new file
        DateFormat format = new SimpleDateFormat("MM-dd-yyyy_HH-mm");
        File crashlog = this.getExternalFile("DankEngineCrash-" + format.format(Calendar.getInstance().getTime()) + ".txt");
        try {
            if (!crashlog.exists()) {
                crashlog.createNewFile();
            }
            // get a file output stream
            FileOutputStream stream = new FileOutputStream(crashlog);
            // write content to file
            IOUtils.write(content, stream, StandardCharsets.UTF_8);
            // cleanup
            stream.close();
        } catch (Exception e){
            Log.e("DankEngine Crash", "An error occured while trying to write a crash log", e);
            return false;
        }
        return true;
    }

    @Override
    public void errorHandler(Exception error) {
        // formulate some basic error stuff
        StringBuilder b = new StringBuilder();
        b.append("Sorry, this game crashed because of:").append(System.lineSeparator());
        b.append(error.getMessage()).append(System.lineSeparator());
        b.append("ANDROID VERSION: ").append(Build.VERSION.RELEASE).append(System.lineSeparator());
        b.append("OS VERSION: ");
        b.append(SystemUtils.OS_NAME).append(" ").append(SystemUtils.OS_VERSION).append(System.lineSeparator());
        b.append("STACKTRACE BELOW:").append(System.lineSeparator());
        b.append(ExceptionUtils.getStackTrace(error));
        this.displaySimpleAlertBox("DankEngine Crash", b.toString(), true);
        // write crash log
        this.writeCrashLog(b.toString());
        // also print to console
        Log.e("DankEngine", "crash", error);
    }

    private void displaySimpleAlertBox(String title, String content, boolean exit){
        // this needs to be ran on the ui thread
        this.act.runOnUiThread(() -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(this.ctx);
            builder.setMessage(content).setTitle(title);
            if (exit) {
                builder.setOnDismissListener(new DialogInterface.OnDismissListener() {
                    @Override
                    public void onDismiss(DialogInterface dialog) {
                        act.finishAffinity();
                        System.exit(0);
                    }
                });
            }
            AlertDialog dialog = builder.create();
            dialog.show();
        });
    }

    @Override
    public MousePos getMousePosition() {
        // TODO: mouse position may be used later, but for now we dont care
        return new MousePos();
    }

    @Override
    public ArrayList<Integer> getKeysDown() {
        // setup the list
        ArrayList<Integer> keys = new ArrayList<>();
        // this code sucks but its the best i got right now
        if (this.input_up) keys.add(DankButtons.INPUT_UP);
        if (this.input_down) keys.add(DankButtons.INPUT_DOWN);
        if (this.input_left) keys.add(DankButtons.INPUT_LEFT);
        if (this.input_right) keys.add(DankButtons.INPUT_RIGHT);
        if (this.input_action) keys.add(DankButtons.INPUT_ACTION);
        if (this.input_cancel) keys.add(DankButtons.INPUT_CANCEL);
        if (this.input_start) keys.add(DankButtons.INPUT_START);
        // return our new list
        return keys;
    }

    @Override
    public void logInfo(String content) {
        Log.d("DankEngine", content);
    }

    @Override
    public void logError(String content) {
        Log.e("DankEngine", content);
    }

    @Override
    public void reset_keys() {
        throw new RuntimeException("STUB");
    }

    private AlertDialog.Builder alertbuilder;
    private String textalert_title = "";
    private EditText textinput;
    @Override
    public void prepareTextPrompt(String window_title) {
        // setup a simple alert for asking for user input
        this.alertbuilder = new AlertDialog.Builder(this.ctx);
        // set the title
        if (this.textalert_title.isBlank()) this.textalert_title = window_title;
        alertbuilder.setTitle(window_title);
        this.textinput = new EditText(this.ctx);
        // config input type
        this.textinput.setInputType(InputType.TYPE_CLASS_TEXT);
        alertbuilder.setView(this.textinput);
    }

    private final Object textprompt_lock = new Object();
    @Override
    public String promptForText() throws InterruptedException {
        // is the old alert null?
        if (this.alertbuilder == null) this.prepareTextPrompt(this.textalert_title);
        final String[] return_value = new String[1];
        // check to make sure we even can
        if (this.alertbuilder == null || this.textinput == null) throw new IllegalStateException("Tried to prompt for text without setting it up first!");
        // finish building the box
        this.alertbuilder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // get the text from the edit text
                return_value[0] = textinput.getText().toString();
                // dumb hack: unset the window title
                textalert_title = "";
                // wake up the thread
                synchronized (textprompt_lock){
                    textprompt_lock.notify();
                }
            }
        });
        this.alertbuilder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        this.alertbuilder.setOnCancelListener(new DialogInterface.OnCancelListener() {
            @Override
            public void onCancel(DialogInterface dialog) {
                Log.d("TextInput", "a text prompt was cancelled");
                dialog.dismiss();
                // put something in the spot, even if empty
                return_value[0] = "";
                // wake up thread
                synchronized (textprompt_lock){
                    textprompt_lock.notify();
                }
            }
        });
        // open the dialog box, needs to be on the ui thread
        this.act.runOnUiThread(() -> {
            this.alertbuilder.show();
        });
        // wait
        synchronized (this.textprompt_lock){
            this.textprompt_lock.wait();
        }
        // null alert builder
        this.alertbuilder = null;
        // done waiting, return that shit
        return return_value[0];
    }

    @Override
    public InputStream getEngineResource(String name) throws IOException {
        // remove the first character from the requested asset
        String new_name = name.substring(1);
        // attempt to read from android's asset folder
        return this.ctx.getAssets().open(new_name);
    }

    @Override
    public String getEngineTextResource(String name) throws IOException {
        // obtain input stream
        InputStream stream = this.getEngineResource(name);
        // convert to string
        String tmp = IOUtils.toString(stream, StandardCharsets.UTF_8);
        // clean up and return
        stream.close();
        return tmp;
    }

    @Override
    public DankGraphic getEngineGraphicResource(String name) throws IOException {
        // get stream
        InputStream stream = this.getEngineResource(name);
        // try to convert this to a bitmap
        Bitmap bitmap = BitmapFactory.decodeStream(stream);
        // clean up
        stream.close();
        // send it out
        return new AndroidGraphic(bitmap);
    }

    @Override
    public DankGraphic generateNewGraphic(int width, int height, boolean transparent) {
        return new AndroidGraphic(height, width, transparent);
    }

    @Override
    public File getExternalFile(String filename) {
        boolean has_perms = this.hasExternalFilePerms();
        // loop until we have it
        while (!has_perms){
            try {
                Thread.sleep(TimeUnit.SECONDS.toMillis(30));
                has_perms = this.hasExternalFilePerms();
            } catch (Exception e){
                throw new RuntimeException(e);
            }
        }
        // once we have it, get whatever file it wants
        File root_folder = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), this.name);
        // check to make sure it actually exists
        if (!root_folder.exists()){
            boolean made = root_folder.mkdir();
            if (!made){
                Log.d("Dankengine", "Missing documents folder? trying different method");
                root_folder = this.ctx.getExternalFilesDir(null);
            }
        }
        // actually make the file
        File thefile = new File(root_folder, filename);
        return thefile;
    }

    private boolean hasExternalFilePerms(){
        // stolen code from another project
        if (Build.VERSION.SDK_INT >= 30){
            Log.d("DankEngine", "Running on android 11+, ignoring storage permissions");
            return true;
        } else {
            int perm = this.ctx.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            if (perm != PackageManager.PERMISSION_GRANTED){
                Log.d("Image Saver", "Prompting user for storage permissions");
                ActivityCompat.requestPermissions(act, new String[] { Manifest.permission.WRITE_EXTERNAL_STORAGE}, 420);
                this.displaySimpleAlertBox("Permissions", "Please grant storage permissions", false);
                return false;
            } else {
                return true;
            }
        }
    }

    @Override
    public void drawRectangleFilled(int x, int y, int width, int height, DankColor color) {
        // setup a new paint
        Paint paint = new Paint();
        paint.setColor(this.convertDanktoAndroid(color));
        paint.setStyle(Paint.Style.FILL);
        paint.setAntiAlias(false);
        // do math to figure out how to rectangle properly
        int rightX = x + width;
        int newy = y + height;
        // draw it
        Rect rectangle = new Rect(x, y, rightX, newy);
        this.canvas.drawRect(rectangle, paint);
    }

    @Override
    public void drawRectangle(int x, int y, int width, int height, DankColor color) {
        // setup a new paint
        Paint paint = new Paint();
        paint.setColor(this.convertDanktoAndroid(color));
        paint.setStyle(Paint.Style.STROKE);
        paint.setAntiAlias(false);
        // do math to figure out how to rectangle properly
        int rightX = x + width;
        int newy = y + height;
        // draw it
        Rect rectangle = new Rect(x, y, rightX, newy);
        this.canvas.drawRect(rectangle, paint);
    }

    @Override
    public void drawTextSimple(int x, int y, DankFont font, DankColor color, String text) {
        Paint paint = new Paint();
        paint.setColor(this.convertDanktoAndroid(color));
        paint.setTextSize(font.getFontsize());
        paint.setAntiAlias(false);
        // draw the text
        this.canvas.drawText(text, x, y, paint);
    }

    @Override
    public void drawTextAdvanced(int x, float y, AttributedCharacterIterator iterator, int breakwidth) {
        // get the font information
        DankFont font = (DankFont) iterator.getAttributes().get(TextAttribute.FONT);
        // reuse the old font paint for this
        this.font_paint.setTextSize(Float.valueOf(font.getFontsize()));
        this.font_paint.setAntiAlias(false);
        // setup for the loop
        StringBuilder b = new StringBuilder();
        List<String> strings = new ArrayList<>();
        // convert iterator to normal string
        String normal = "";
        // first character would get skipped if we didnt do this
        normal += iterator.current();
        while (iterator.getIndex() < iterator.getEndIndex()){
            normal += iterator.next();
        }
        // setup loop
        int count = 0;
        while (count < normal.length()){
            // add a new character
            char character = normal.charAt(count);
            b.append(character);
            // calculate the bounds
            String tmp = b.toString();
            Rect rectangle = new Rect();
            this.font_paint.getTextBounds(tmp, 0, tmp.length(), rectangle);
            int text_width = rectangle.width();
            if (text_width >= breakwidth){
                // chop the last character off the string
                String lastchar = tmp.substring(tmp.length() - 1);
                // now make a copy of the string but with the last character removed
                String tmp2 = tmp.substring(0, tmp.length() - 1);
                // add to our string list
                strings.add(tmp2);
                // reset the string builder
                b = new StringBuilder();
                // put the character we sliced off in this
                b.append(lastchar);
            }
            count++;
        }
        // always add the last iteration to the list
        strings.add(b.toString());
        // draw all the strings
        float newy = y;
        Rect bounds = new Rect();
        for (int i = 0; i < strings.size(); i++){
            try {
                if (i == (strings.size() - 1)) {
                    // get the string
                    String work = strings.get(i);
                    // yank the last character
                    work = work.substring(0, work.length() - 1);
                    strings.set(i, work);
                }
            } catch (Exception e){
                Log.d("TextDrawAdvanced", "skipping trimming this string");
            }
            String s = strings.get(i);
            // resume drawing below
            this.canvas.drawText(s, x, newy, this.font_paint);
            this.font_paint.getTextBounds(s, 0, s.length(), bounds);
            newy += (float) bounds.height();
        }

    }

    @Override
    public void drawPolygon(int[] x, int[] y, int points, DankColor color) {
        // setup a new paint
        Paint thepaint = new Paint();
        thepaint.setColor(this.convertDanktoAndroid(color));
        thepaint.setStyle(Paint.Style.STROKE);
        thepaint.setAntiAlias(false);
        // setup a path?
        Path path = new Path();
        path.reset();
        // loop thru all the points
        path.moveTo(x[0], y[0]);
        for (int i = 0; i < points; i++){
            path.lineTo(x[i], y[i]);
        }
        // we apparently need this
        path.lineTo(x[0], y[0]);
        // draw it
        this.canvas.drawPath(path, thepaint);
    }

    @Override
    public void drawPolygonFilled(int[] x, int[] y, int points, DankColor color) {
        // setup a new paint
        Paint thepaint = new Paint();
        thepaint.setColor(this.convertDanktoAndroid(color));
        thepaint.setStyle(Paint.Style.FILL);
        thepaint.setAntiAlias(false);
        // setup a path?
        Path path = new Path();
        path.reset();
        // loop thru all the points
        path.moveTo(x[0], y[0]);
        for (int i = 0; i < points; i++){
            path.lineTo(x[i], y[i]);
        }
        // we apparently need this
        path.lineTo(x[0], y[0]);
        // draw it
        this.canvas.drawPath(path, thepaint);
    }

    @Override
    public void drawCircle(int x, int y, int radius, DankColor Color) {
        // setup paint
        Paint thepaint = new Paint();
        thepaint.setColor(this.convertDanktoAndroid(Color));
        thepaint.setStyle(Paint.Style.STROKE);
        thepaint.setAntiAlias(false);
        // do stupid math first
        int rightX = x + radius;
        int newy = y + radius;
        // then draw a "circle"
        this.canvas.drawOval(x, y, rightX, newy, thepaint);
    }

    @Override
    public void drawCircleFilled(int x, int y, int radius, DankColor Color) {
        // setup paint
        Paint thepaint = new Paint();
        thepaint.setColor(this.convertDanktoAndroid(Color));
        thepaint.setStyle(Paint.Style.FILL);
        thepaint.setAntiAlias(false);
        // do stupid math first
        int rightX = x + radius;
        int newy = y + radius;
        // then draw a "circle"
        this.canvas.drawOval(x, y, rightX, newy, thepaint);
    }

    @Override
    public void setColor(DankColor color) {
        // this is always font related, so set the font related thing
        this.font_paint.setColor(this.convertDanktoAndroid(color));
    }

    @Override
    public void renderFrame() {
        // convert to bitmap drawable
        BitmapDrawable drawable = new BitmapDrawable(this.frame);
        // TODO: this looks like shit in the emulator, but make it an option if you want it
        drawable.getPaint().setFilterBitmap(true);
        // show the frame to the screen
        // needs to run on the UI thread
        this.act.runOnUiThread(() -> {
            this.gameView.setImageDrawable(drawable);
        });
    }

    @Override
    public void createEmptyFrame(int height, int width) {
        // create a new bitmap image
        this.frame = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
        this.canvas = new Canvas(this.frame);
        // hack: fill canvas with white
        this.canvas.drawColor(Color.WHITE);
    }

    @Override
    public void cleanupGraphics() {
        // TODO: we may not need this.
    }

    private boolean should_recycle = false;

    @Override
    public void flushFrame() {
        // set flag
        this.should_recycle = true;
    }

    @Override
    public AttributedString makeAttributeString(String content, DankFont font) {
        // TODO: figure this shit out later?
        Hashtable<TextAttribute, Object> map = new Hashtable<>();
        map.put(TextAttribute.FONT, font);
        return new AttributedString(content, map);
    }

    /**
     * converts a DankEngine DankColor to an Android paint color
     * @param dolor DankColor to convert
     * @return
     */
    private int convertDanktoAndroid(DankColor dolor){
        int convert;
        if (dolor.isHas_alpha()){
            convert = Color.argb(dolor.getAlpha(), dolor.getRed(), dolor.getGreen(), dolor.getBlue());
        } else {
            convert = Color.argb(255, dolor.getRed(), dolor.getGreen(), dolor.getBlue());
        }
        return convert;
    }
    private Paint font_paint = null;

    @Override
    public void setupDrawString(DankFont font, DankColor color) {
        // init the colors of the pain
        Paint paint = new Paint();
        paint.setColor(this.convertDanktoAndroid(color));
        paint.setTextSize(font.getFontsize());
        paint.setAntiAlias(false);
        this.font_paint = paint;
    }

    @Override
    public void drawString(String text, int x, int y) {
        // make sure its not null
        if (this.font_paint == null) throw new IllegalStateException("You did not call setupDrawString first!");
        // draw the text
        this.canvas.drawText(text, x, y, this.font_paint);
    }

    @Override
    public Object getRawGraphicsAPI() {
        return this.canvas;
    }
}
