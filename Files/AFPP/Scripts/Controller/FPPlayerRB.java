package JAVARuntime;

// Useful imports
import java.util.*;

/** @Author Lucas Leandro (ITsMagic Founder) */
public class FPPlayerRB extends Component implements IFPPlayer {

  @Override
  public String getComponentMenu() {
    return "AFPP";
  }

  @Order(idx = {-8})
  public float walkSpeed = 2;

  @Order(idx = {-7})
  public float runSpeed = 4;

  @Order(idx = {-6})
  public float moveLerpSpeed = 2;

  @Order(idx = {-5})
  public float jumpSpeed = 5;

  @Order(idx = {-4})
  public float horizontalSensitivity = 10f;

  @Order(idx = {-3})
  public float verticalSensitivity = 6f;

  @Order(idx = {-2})
  public float cameraMinAngle = -89;

  @Order(idx = {-1})
  public float cameraMaxAngle = 89;

  @Order(idx = {1})
  public SpatialObject foot;

  @Order(idx = {10})
  public Value friction = new Value(1, 0);

  private Rigidbody rb;
  private AFPPCamera ac;
  private IFPController ct;
  private IFPStepsEmitter se;
  private StandUp su;
  private float appliedSpeed = 0;
  private Vector2 zero = new Vector2();
  private Vector3 footGP;
  private Vector3 footScale;
  private boolean grounded = false;
  private boolean jumped = false;
  private int jumpedDelayFrames = 0;
  private boolean walking;
  private Vector2 walkVector = new Vector2();
  private Set<Component> waterTriggers = new HashSet();

  /// Run only once
  @Override
  public void start() {}

  /// Repeat every frame
  @Override
  public void repeat() {
    getCT();
    if (ct == null) {
      Console.log("AFPP Needs a IFPController component...");
      return;
    }
    getRB();
    getSU();
    if (su == null) {
      myObject.addComponent(new StandUp());
      return;
    }

    checkGround();
    move();
    rotate();
    emitSteps();
  }

  @Override
  public void posPhysics() {
    handleCollisions();
  }

  private void checkGround() {
    grounded = false;
    for (int x = 0; x < rb.getCollisionsCount(); x++) {
      Collision col = rb.getCollisionAt(x);

      if (isContactInFoot(col.contactPoint)) {
        grounded = true;
        return;
      }

      for (int y = 0; y < col.contactCount(); y++) {
        Collision.Contact con = col.contactAt(y);

        if (isContactInFoot(con.contactPoint)) {
          grounded = true;
          return;
        }
      }
    }
  }

  private void move() {
    footGP = foot.globalPosition;
    footScale = foot.globalScale;

    Vector2 joy = ct.getWalkDir();
    if (joy == null) joy = zero;
    float speed = (ct.wantRun()) ? runSpeed : walkSpeed;
    appliedSpeed = Math.lerpInSeconds(appliedSpeed, speed, moveLerpSpeed);

    Vector3 forward = myObject.forward();
    forward *= joy.y * appliedSpeed;

    Vector3 right = myObject.right();
    right *= joy.x * -appliedSpeed;

    Vector3 velocity = rb.velocity;
    float gravity = velocity.y;

    velocity = forward + right;
    handleMovement(velocity);
    velocity.y = gravity;

    walkVector.x = velocity.x;
    walkVector.y = velocity.z;
    walking = (walkVector.sqrLength() > 0);

    if (jumped) {
      jumpedDelayFrames--;
      if (jumpedDelayFrames <= 0) {
        jumped = false;
      }
    }

    if (grounded && !jumped && ct.wantJump()) {
      velocity.y = velocity.y + jumpSpeed;
      jumped = true;
      jumpedDelayFrames = 3;

      if (se != null) {
        se.prepareImmediate();
      }
    }

    rb.velocity = velocity;

    if (joy.sqrLength() > 0) {
      rb.friction = friction.onWalking;
    } else {
      rb.friction = friction.onIdle;
    }
  }

  private void emitSteps() {
    if (walking) {
      getSE();
      if (se != null) {
        if (grounded) {
          se.onWalk(walkVector.length(), rb, this);
        }
      }
    }
  }

  private void rotate() {
    Vector2 slide = ct.getSlideAxis();
    if (slide == null) slide = zero;

    /// horizontal slide
    su.rotateInSeconds(-slide.getX() * horizontalSensitivity * 360 * 0.0041f);

    /// vertical slide
    getAC();
    if (ac == null) {
      Console.log("AFPPCamera was not found...");
      return;
    }
    ac.minAngle = cameraMinAngle;
    ac.maxAngle = cameraMaxAngle;
    ac.currentAngle += -slide.getY() * verticalSensitivity * 90 * 0.0008f;
    ac.set();
  }

  private void handleMovement(Vector3 moveDir) {
    for (int x = 0; x < rb.getCollisionsCount(); x++) {
      Collision col = rb.getCollisionAt(x);
      if (col.otherPhysics instanceof ForceField || col.otherPhysics instanceof AreaTrigger) {
        continue;
      } 
      pushBack(moveDir, col.normal, col.distance, col.contactPoint);

      for (int y = 0; y < col.contactCount(); y++) {
        Collision.Contact con = col.contactAt(y);

        pushBack(moveDir, con.normal, con.distance, con.contactPoint);
      }
    }
  }

  private void pushBack(Vector3 d, Vector3 n, float i, Vector3 p) {
    if (isContactInFoot(p)) return;

    float dot = d.normalize().dot(n);
    if (dot < 0) {
      Vector3 redutor = d * dot;
      d = d - redutor;
    }
  }

  private void handleCollisions() {
    Vector3 pos = myObject.position.copy();

    float scale = -0.2f;
    float d = 0;
    for (int x = 0; x < rb.getCollisionsCount(); x++) {
      Collision col = rb.getCollisionAt(x);
      if (col.otherPhysics instanceof ForceField || col.otherPhysics instanceof AreaTrigger) {
        continue;
      }
      d = col.distance * scale;
      pos.sumLocal(col.normal * d);

      for (int y = 0; y < col.contactCount(); y++) {
        Collision.Contact con = col.contactAt(y);
        d = con.distance * scale;
        pos.sumLocal(con.normal * d);
      }
    }

    myObject.position = pos;
  }

  private boolean isContactInFoot(Vector3 p) {

    // check if contact point is inside foot area
    {
      float x_max = footGP.x + (footScale.x / 2f);
      float x_min = footGP.x - (footScale.x / 2f);
      float z_max = footGP.z + (footScale.z / 2f);
      float z_min = footGP.z - (footScale.z / 2f);
      float y_max = footGP.y + (footScale.y / 2f);
      float y_min = footGP.y - (footScale.y / 2f);
      if ((p.x <= x_max && p.x >= x_min)
          && (p.y <= y_max && p.y >= y_min)
          && (p.z <= z_max && p.z >= z_min)) {
        return true;
      }
    }
    return false;
  }

  private AFPPCamera getAC() {
    if (ac == null) {
      ac = myObject.findComponentInChildren(AFPPCamera.class);
    }
    return ac;
  }

  private Rigidbody getRB() {
    if (rb == null) {
      if (myObject.getPhysics().getPhysicsEntity() instanceof Rigidbody) {
        rb = (Rigidbody) myObject.getPhysics().getPhysicsEntity();
      } else {
        print(this.getClass().getSimpleName() + " needs to be attached on a Rigidbody object");
      }
    }
    return rb;
  }

  private IFPController getCT() {
    if (ct == null) {
      for (int x = 0; x < myObject.componentCount(); x++) {
        Component c = myObject.getComponentsAt(x);
        if (c instanceof IFPController) {
          ct = (IFPController) c;
          break;
        }
      }
    }
    return ct;
  }

  private StandUp getSU() {
    if (su == null) {
      su = myObject.findComponent(StandUp.class);
    }
    return su;
  }

  private IFPStepsEmitter getSE() {
    if (se == null) {
      for (int x = 0; x < myObject.componentCount(); x++) {
        Component c = myObject.getComponentsAt(x);
        if (c instanceof IFPStepsEmitter) {
          se = (IFPStepsEmitter) c;
          break;
        }
      }
    }
    return se;
  }

  /* Override */
  public void addWaterTrigger(Component comp) {
    waterTriggers.add(comp);
  }

  /* Override */
  public void removeWaterTrigger(Component comp) {
    waterTriggers.remove(comp);
  }

  /* Override */
  public boolean isOnWater() {
    return !waterTriggers.isEmpty();
  }

  public class Value {
    public float onIdle = 0;
    public float onWalking = 1;

    public Value() {}

    public Value(float x, float y) {
      this.onIdle = x;
      this.onWalking = y;
    }
  }
}
