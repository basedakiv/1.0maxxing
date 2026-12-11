package com.basedakiv.maxxing.player;

import com.badlogic.gdx.math.Vector2;


public class PlayerPhysics {

    private final float gravity;
    private final float moveSpeed;
    private final float jumpSpeed;
    private final Vector2 velocity;
    private boolean grounded;

    public PlayerPhysics( float gravity, float  moveSpeed, float jumpSpeed) {
        this.gravity = gravity;
        this.moveSpeed = moveSpeed;
        this.jumpSpeed = jumpSpeed;
        this.velocity = new Vector2(0f, 0f);
        this. grounded = false;

    }

    public void moveHorizontal(float direction) {
        velocity.x = direction * moveSpeed;

    }

    public void jump(){
        if(grounded) {
            velocity.y = jumpSpeed;
            grounded = false;
        }

    }

    public void update(Vector2 position, float delta){
        if (!grounded){
            velocity.y -= gravity * delta;
        }
        position.x += velocity.x * delta;
        position.y += velocity.y *delta;
    }


    public void setGrounded(boolean grounded){
        this.grounded =grounded;
        if (grounded && velocity.y < 0f ) {
            velocity.y = 0f;
        }

    }

    public boolean isGrounded() {
        return grounded;
    }
    public Vector2 getVelocity(){
        return velocity;
    }

    }
 //----
