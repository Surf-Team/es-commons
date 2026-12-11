package ru.es.math;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Random;

public class RndSecretTest
{
	@Test
	public void hashAndPassFormat()
	{
		String hash = Rnd.generateRandomHash(100);
		Assertions.assertEquals(100, hash.length());
		Assertions.assertTrue(hash.matches("[a-zA-Z0-9]+"));

		String pass = Rnd.generateRandomPass(8);
		Assertions.assertEquals(8, pass.length());
		Assertions.assertTrue(pass.matches("[a-z0-9]+"));
	}

	@Test
	public void secretsDoNotDependOnMTRandomState() throws Exception
	{
		Field rndField = Rnd.class.getDeclaredField("_rnd");
		rndField.setAccessible(true);
		Object original = rndField.get(null);
		Constructor<?> mt = Class.forName("ru.es.math.Rnd$MTRandom").getDeclaredConstructor(long.class);
		mt.setAccessible(true);
		try
		{
			rndField.set(null, mt.newInstance(42L));
			long before = ((Random) mt.newInstance(42L)).nextLong();
			String hash1 = Rnd.generateRandomHash(40);
			String pass1 = Rnd.generateRandomPass(8);
			Assertions.assertEquals(before, ((Random) rndField.get(null)).nextLong(), "generateRandomHash/Pass не должны использовать MTRandom");

			rndField.set(null, mt.newInstance(42L));
			String hash2 = Rnd.generateRandomHash(40);
			String pass2 = Rnd.generateRandomPass(8);

			Assertions.assertNotEquals(hash1, hash2);
			Assertions.assertNotEquals(pass1, pass2);
		}
		finally
		{
			rndField.set(null, original);
		}
	}
}
