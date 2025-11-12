package backpackhero.model;
/* Hero.java
 * Représente le héros : points de vie, protection, énergie, mana et état du joueur.
 */
public class Hero {
	public static final int MAX_HP = 40;

	  private int hp = MAX_HP;
	  private int protection = 0;   
	  private int energy = 3;       
	  private int mana = 0;
	  private int maxMana = 0;

	  public int hp() { 
		  	return hp; 
		  }
	  
	  public int protection() { 
		  return protection; 
		  }
	  
	  public int energy() { 
		  return energy; 
		  }
	  
	  public int mana() { 
		  return mana; 
		  }
	  
	  public int maxMana() { 
		  return maxMana; 
		  }
	  

	  public void resetHeroTurn() { 
		  energy = 3;
		  protection = 0;
		  }
	  
	  public void addProtection(int p) {
		    if (p <= 0) return;
		    protection += p;
		  }
	  
	  public void takeDamage(int dmg) {
		  if (dmg < 0)
			  throw new IllegalArgumentException("Damage must be positive");
		  int effective = Math.max(0, dmg - protection);
		  hp = Math.max(0, hp - effective);
		  protection = Math.max(0, protection - dmg);
	  }
	  
	  public boolean spendEnergy(int cost) {
		  if (cost < 0) 
			  throw new IllegalArgumentException("cost must be positive");
		  if (energy < cost) 
			  return false;
		  energy -= cost; 
		  return true;
	  }
	  
	  public void setMaxMana(int value) { 
		    if (value < 0)
		        throw new IllegalArgumentException("value must be positive");
		    maxMana = value;
		    if (mana > maxMana)
		        mana = maxMana;
		}

	  
	  public void gainMana(int value) {
		    if (value < 0)
		        throw new IllegalArgumentException("value must be positive");
		    mana = Math.min(maxMana, mana + value);
		}

	  
	  public boolean spendMana(int cost) {
	    if (mana < cost) return false;
	    mana -= cost; return true;
	  }
	  
	  public boolean isDead() { 
		  return hp <= 0; 
		  }
}
