package netlib;
import java.util.random.RandomGenerator;

public class SampleEntity extends NetworkEntity {
    private int secretValue;

    public SampleEntity(int secretValue, int x, int y) {
        super(x, y);
        this.secretValue = secretValue;
    }

    @Override
    public boolean update() {
        //setSecretValue(secretValue + RandomGenerator.getDefault().nextInt(-10, 11));
        //setY(y + RandomGenerator.getDefault().nextInt(-10, 11));
        setY(69);

        if (x > 50) {
            return true;
        }

        return super.update();
    }

    public int getSecretValue() {
        return secretValue;
    }

    public void setSecretValue(int secretValue) {
        trackChange(this.secretValue, secretValue);
        this.secretValue = secretValue;
    }
}
