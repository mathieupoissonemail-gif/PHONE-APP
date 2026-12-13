package nz.phoneapp;

public class UpdateTransferTest {
    public static void main(String[] args) {
        UpdateTransfer t = new UpdateTransfer();
        assert !t.full();
        t.patchBytes += 12;
        assert t.choose(UpdateTransfer.Choice.RETRY);
        assert !t.full() && t.retries == 1;
        assert !t.choose(UpdateTransfer.Choice.CANCEL);
        assert !t.choose(UpdateTransfer.Choice.FULL) && !t.full();
        t = new UpdateTransfer();
        assert t.choose(UpdateTransfer.Choice.FULL) && t.full();
        t.fullBytes += 15;
        assert t.summary().contains("fullBytes=15");
    }
}
