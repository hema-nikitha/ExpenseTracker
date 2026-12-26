package serialization;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.OutputStream;

// Used in Task 13: an ObjectOutputStream that does NOT write a second header
public class AppendingObjectOutputStream extends ObjectOutputStream {

    public AppendingObjectOutputStream(OutputStream out) throws IOException {
        super(out);
    }

    @Override
    protected void writeStreamHeader() throws IOException {
        reset();   // skip the header, because the file already has one
    }
}
