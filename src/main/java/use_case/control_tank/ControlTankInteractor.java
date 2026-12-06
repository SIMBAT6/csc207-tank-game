package use_case.control_tank;

import java.util.ArrayList;
import java.util.List;

import entity.Bullet;
import entity.Match;
import entity.Maze;
import entity.Tank;

/**
 * Control Tank (UC3): runs one game tick. The rules live in the entities; this class only
 * runs the steps of a tick in order:
 * <ol>
 *   <li>each tank turns, drives, cools down and fires if asked; new bullets are moved along
 *       the barrel to its tip;</li>
 *   <li>each bullet moves {@code getStepsPerTick()} steps, checking for hits after every step,
 *       then ages by one tick;</li>
 *   <li>expired bullets are removed;</li>
 *   <li>the presenter gets the frame. On the tick that leaves fewer than two tanks alive it is told, once, that
 *       the round is over; later frames, until End Round scores the round, still carry the winner.</li>
 * </ol>
 * Scoring the round is End Round's job (UC5), so this class never calls {@code Match.endRound}.
 */
public class ControlTankInteractor implements ControlTankInputBoundary {
    private final ControlTankDataAccessInterface dataAccess;
    private final ControlTankOutputBoundary presenter;

    public ControlTankInteractor(ControlTankDataAccessInterface dataAccess,
                                 ControlTankOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(ControlTankInputData inputData) {
        final Match match = dataAccess.getCurrentMatch();
        if (match != null && !match.isRoundOver()) {
            runTick(match, inputData);
        }
    }

    private void runTick(Match match, ControlTankInputData inputData) {
        final List<Tank> tanks = List.of(match.getTank1(), match.getTank2());
        final boolean bothAlive = match.getTank1().isAlive() && match.getTank2().isAlive();

        controlTank(match.getTank1(), inputData.getPlayer1(), match, tanks);
        controlTank(match.getTank2(), inputData.getPlayer2(), match, tanks);
        for (Bullet bullet : match.getBullets()) {
            moveBullet(bullet, tanks, match.getMaze());
        }
        match.getBullets().removeIf(Bullet::isExpired);

        final ControlTankOutputData outputData = toOutputData(match, tanks);
        // Only the tick that ends the round reports it. Looking at the tanks, not at an earlier report, means a
        // kill on the very first tick of a new round is reported too.
        if (bothAlive && outputData.isRoundOver()) {
            presenter.prepareRoundOverView(outputData);
        }
        else {
            presenter.prepareTickView(outputData);
        }
    }

    private void controlTank(Tank tank, TankCommand command, Match match, List<Tank> tanks) {
        tank.rotate(command.getTurn());
        tank.drive(command.getDrive(), match.getMaze());
        tank.coolDown();
        if (command.isFire() && tank.canFire(activeBullets(match, tank.getId()))) {
            for (Bullet bullet : tank.fire()) {
                launch(bullet, tank.getBarrelLength(), tanks, match.getMaze());
                match.getBullets().add(bullet);
            }
        }
    }

    /**
     * Weapons create bullets at the tank's centre. Moving them to the barrel tip with normal
     * steps means a barrel touching a wall makes the bullet bounce instead of starting inside
     * the wall, and a shot fired point-blank still hits the tank in front.
     *
     * @param bullet       the new bullet, at the tank's centre
     * @param barrelLength how far the barrel tip is from the centre
     * @param tanks        both tanks, checked for hits after every step
     * @param maze         the maze the bullet bounces in
     */
    private static void launch(Bullet bullet, double barrelLength, List<Tank> tanks, Maze maze) {
        final double speed = Math.hypot(bullet.getVelocityX(), bullet.getVelocityY());
        if (speed > 0) {
            final int steps = (int) Math.ceil(barrelLength / speed);
            for (int step = 0; step < steps && !bullet.isExpired() && bullet.getStepsPerTick() > 0; step++) {
                step(bullet, tanks, maze);
            }
        }
    }

    private static int activeBullets(Match match, int ownerId) {
        int count = 0;
        for (Bullet bullet : match.getBullets()) {
            if (bullet.getOwnerId() == ownerId && !bullet.isExpired()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Moves a bullet step by step so a fast bullet can't skip over a tank. The step count is
     * read again every step: a laser beam that stops on a tank asks for no more steps.
     *
     * @param bullet the bullet to move
     * @param tanks  both tanks, checked for hits after every step
     * @param maze   the maze the bullet bounces in
     */
    private static void moveBullet(Bullet bullet, List<Tank> tanks, Maze maze) {
        for (int step = 0; step < bullet.getStepsPerTick() && !bullet.isExpired(); step++) {
            step(bullet, tanks, maze);
        }
        bullet.age();
    }

    /**
     * One step of a bullet, then a hit check against each tank.
     *
     * @param bullet the bullet to move
     * @param tanks  both tanks
     * @param maze   the maze the bullet bounces in
     */
    private static void step(Bullet bullet, List<Tank> tanks, Maze maze) {
        bullet.update(maze);
        for (Tank tank : tanks) {
            if (bullet.hits(tank)) {
                tank.takeHit();
                bullet.onHitTank();
            }
        }
    }

    private static int winner(Tank tank1, Tank tank2) {
        final int winner;
        if (tank1.isAlive() && tank2.isAlive()) {
            winner = Match.NO_WINNER;
        }
        else if (tank1.isAlive()) {
            winner = Match.PLAYER_1;
        }
        else if (tank2.isAlive()) {
            winner = Match.PLAYER_2;
        }
        else {
            winner = Match.DRAW;
        }
        return winner;
    }

    private static ControlTankOutputData toOutputData(Match match, List<Tank> tanks) {
        final List<ControlTankOutputData.TankData> tankData = new ArrayList<>();
        for (Tank tank : tanks) {
            tankData.add(new ControlTankOutputData.TankData(tank.getId(), tank.getX(), tank.getY(),
                    tank.getAngle(), tank.getRadius(), tank.isAlive(), tank.isShielded()));
        }
        final List<ControlTankOutputData.BulletData> bulletData = new ArrayList<>();
        for (Bullet bullet : match.getBullets()) {
            bulletData.add(new ControlTankOutputData.BulletData(
                    bullet.getOwnerId(), bullet.getRadius(), bullet.getPath()));
        }
        return new ControlTankOutputData(tankData, bulletData, winner(match.getTank1(), match.getTank2()));
    }
}
